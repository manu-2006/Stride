-- Stride: login, cloud sync, friends and groups. Run once in Supabase > SQL Editor.
create table public.stride_profiles(
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text not null check (char_length(display_name) between 1 and 40),
  friend_code text not null unique,
  created_at timestamptz not null default now());
create table public.stride_daily(
  user_id uuid not null references auth.users(id) on delete cascade,
  day date not null,
  steps integer not null check (steps between 0 and 200000),
  primary key (user_id, day));
create table public.stride_friendships(
  requester uuid not null references auth.users(id) on delete cascade,
  addressee uuid not null references auth.users(id) on delete cascade,
  status text not null default 'accepted' check (status in ('accepted','pending')),
  created_at timestamptz not null default now(),
  primary key (requester, addressee), check (requester <> addressee));
create index stride_friendships_addressee_idx on public.stride_friendships(addressee);
create table public.stride_groups(
  id uuid primary key default gen_random_uuid(),
  name text not null check (char_length(name) between 1 and 40),
  code text not null unique default upper(substr(md5(gen_random_uuid()::text),1,6)),
  owner uuid not null references auth.users(id) on delete cascade,
  created_at timestamptz not null default now());
create index stride_groups_owner_idx on public.stride_groups(owner);
create table public.stride_group_members(
  group_id uuid not null references public.stride_groups(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  joined_at timestamptz not null default now(),
  primary key (group_id, user_id));
create index stride_group_members_user_idx on public.stride_group_members(user_id);

alter table public.stride_profiles enable row level security;
alter table public.stride_daily enable row level security;
alter table public.stride_friendships enable row level security;
alter table public.stride_groups enable row level security;
alter table public.stride_group_members enable row level security;

create policy stride_profiles_sel on public.stride_profiles for select to authenticated using (id = (select auth.uid()));
create policy stride_profiles_upd on public.stride_profiles for update to authenticated using (id = (select auth.uid())) with check (id = (select auth.uid()));
create policy stride_daily_all on public.stride_daily for all to authenticated using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));
create policy stride_fr_sel on public.stride_friendships for select to authenticated using (requester = (select auth.uid()) or addressee = (select auth.uid()));
create policy stride_fr_del on public.stride_friendships for delete to authenticated using (requester = (select auth.uid()) or addressee = (select auth.uid()));
create policy stride_groups_sel on public.stride_groups for select to authenticated using (exists (select 1 from public.stride_group_members m where m.group_id = stride_groups.id and m.user_id = (select auth.uid())));
create policy stride_members_sel on public.stride_group_members for select to authenticated using (user_id = (select auth.uid()));
create policy stride_members_del on public.stride_group_members for delete to authenticated using (user_id = (select auth.uid()));

create function public.stride_me(p_name text default null)
returns table(uid uuid, dname text, fcode text)
language plpgsql security definer set search_path = '' as $$
begin
  if auth.uid() is null then raise exception 'not authenticated'; end if;
  insert into public.stride_profiles(id, display_name, friend_code)
  values (auth.uid(), left(coalesce(nullif(trim(p_name),''),'Walker'),40), upper(substr(md5(gen_random_uuid()::text),1,6)))
  on conflict (id) do nothing;
  return query select p.id, p.display_name, p.friend_code from public.stride_profiles p where p.id = auth.uid();
end $$;

create function public.stride_add_friend(p_code text)
returns text
language plpgsql security definer set search_path = '' as $$
declare t public.stride_profiles;
begin
  if auth.uid() is null then raise exception 'not authenticated'; end if;
  select * into t from public.stride_profiles where friend_code = upper(trim(p_code));
  if not found then raise exception 'No user with that code'; end if;
  if t.id = auth.uid() then raise exception 'That is your own code'; end if;
  if not exists (select 1 from public.stride_friendships f where (f.requester = auth.uid() and f.addressee = t.id) or (f.requester = t.id and f.addressee = auth.uid())) then
    insert into public.stride_friendships(requester, addressee, status) values (auth.uid(), t.id, 'accepted');
  end if;
  return t.display_name;
end $$;

create function public.stride_create_group(p_name text)
returns table(gid uuid, gname text, gcode text)
language plpgsql security definer set search_path = '' as $$
declare g public.stride_groups;
begin
  if auth.uid() is null then raise exception 'not authenticated'; end if;
  if char_length(trim(coalesce(p_name,''))) = 0 then raise exception 'Name required'; end if;
  insert into public.stride_groups(name, owner) values (left(trim(p_name),40), auth.uid()) returning * into g;
  insert into public.stride_group_members(group_id, user_id) values (g.id, auth.uid());
  return query select g.id, g.name, g.code;
end $$;

create function public.stride_join_group(p_code text)
returns table(gid uuid, gname text, gcode text)
language plpgsql security definer set search_path = '' as $$
declare g public.stride_groups;
begin
  if auth.uid() is null then raise exception 'not authenticated'; end if;
  select * into g from public.stride_groups where code = upper(trim(p_code));
  if not found then raise exception 'No group with that code'; end if;
  insert into public.stride_group_members(group_id, user_id) values (g.id, auth.uid()) on conflict do nothing;
  return query select g.id, g.name, g.code;
end $$;

create function public.stride_board(p_group uuid, p_from date, p_to date)
returns table(uid uuid, dname text, total bigint, me boolean)
language plpgsql security definer set search_path = '' stable as $$
begin
  if auth.uid() is null then raise exception 'not authenticated'; end if;
  if p_group is not null and not exists (select 1 from public.stride_group_members m where m.group_id = p_group and m.user_id = auth.uid()) then
    raise exception 'not a member';
  end if;
  return query
  select p.id, p.display_name, coalesce(sum(d.steps), 0)::bigint, p.id = auth.uid()
  from public.stride_profiles p
  left join public.stride_daily d on d.user_id = p.id and d.day between p_from and p_to
  where case when p_group is null then
      (p.id = auth.uid() or exists (select 1 from public.stride_friendships f where f.status = 'accepted' and ((f.requester = auth.uid() and f.addressee = p.id) or (f.addressee = auth.uid() and f.requester = p.id))))
    else exists (select 1 from public.stride_group_members m where m.group_id = p_group and m.user_id = p.id) end
  group by p.id, p.display_name
  order by 3 desc, 2
  limit 50;
end $$;

revoke all on function public.stride_me(text) from public, anon;
revoke all on function public.stride_add_friend(text) from public, anon;
revoke all on function public.stride_create_group(text) from public, anon;
revoke all on function public.stride_join_group(text) from public, anon;
revoke all on function public.stride_board(uuid, date, date) from public, anon;
grant execute on function public.stride_me(text) to authenticated;
grant execute on function public.stride_add_friend(text) to authenticated;
grant execute on function public.stride_create_group(text) to authenticated;
grant execute on function public.stride_join_group(text) to authenticated;
grant execute on function public.stride_board(uuid, date, date) to authenticated;
