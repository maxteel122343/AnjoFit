-- =============================================================================
-- ANJOFIT — SCHEMA COMPLETO SUPABASE (PostgreSQL + RLS + Triggers + Storage)
-- Projeto alvo: https://vzcvtrjikhjsznxrrwoh.supabase.co
-- Cole este arquivo inteiro no SQL Editor do Supabase e clique em RUN.
-- =============================================================================

create extension if not exists "pgcrypto";

-- -----------------------------------------------------------------------------
-- 1. FUNÇÃO UTILITÁRIA: MÊS DE COBRANÇA (America/Sao_Paulo) -> 'YYYY-MM'
-- -----------------------------------------------------------------------------
create or replace function public.current_billing_month()
returns text
language sql
stable
as $$
  select to_char((now() at time zone 'America/Sao_Paulo'), 'YYYY-MM');
$$;

-- -----------------------------------------------------------------------------
-- 2. PERFIS (DUAL MODE: Solicitante <-> Anjo)
-- -----------------------------------------------------------------------------
create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null default 'Novo Membro',
  bio text not null default '',
  city text not null default 'São Paulo',
  state text not null default 'SP',
  avatar_url text,
  cover_url text,
  active_role text not null default 'solicitante' check (active_role in ('solicitante', 'anjo')),
  is_verified boolean not null default false,
  story_text text not null default '',
  story_quote text not null default '',
  theme_layout text not null default 'classic' check (theme_layout in ('classic', 'emotional', 'angel', 'minimalist')),
  theme_color text not null default 'purple' check (theme_color in ('purple', 'pink', 'gold')),
  featured_sections text[] not null default array['sobre_mim', 'especialidades', 'servicos', 'formacoes'],
  is_premium_active boolean not null default false,
  people_helped_count integer not null default 0,
  rating_avg numeric(3,2) not null default 0.0,
  rating_count integer not null default 0,
  total_received_cents integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists idx_profiles_role_ranking
  on public.profiles (people_helped_count desc, rating_avg desc);

-- Auto-cria perfil ao cadastrar usuário no Supabase Auth
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  insert into public.profiles (id, full_name, city, state)
  values (
    new.id,
    coalesce(new.raw_user_meta_data->>'full_name', split_part(new.email, '@', 1)),
    coalesce(new.raw_user_meta_data->>'city', 'São Paulo'),
    coalesce(new.raw_user_meta_data->>'state', 'SP')
  )
  on conflict (id) do nothing;
  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.handle_new_user();

-- -----------------------------------------------------------------------------
-- 3. ACADEMIAS PARCEIRAS & EQUIPE VALIDADORA DE QR CODE
-- -----------------------------------------------------------------------------
create table if not exists public.partner_gyms (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  logo_url text,
  neighborhood text not null,
  city text not null default 'São Paulo',
  state text not null default 'SP',
  address text not null default '',
  latitude double precision,
  longitude double precision,
  rating_avg numeric(3,2) not null default 4.8,
  review_count integer not null default 0,
  has_free_trial boolean not null default true,
  is_featured boolean not null default false,
  is_active boolean not null default true,
  amenities text[] not null default array['Musculação', 'Cardio', 'Vestiário'],
  joined_at timestamptz not null default now(),
  left_at timestamptz
);

create index if not exists idx_partner_gyms_city_active
  on public.partner_gyms (city, is_active, is_featured desc);

create table if not exists public.gym_staff_roles (
  id uuid primary key default gen_random_uuid(),
  gym_id uuid not null references public.partner_gyms(id) on delete cascade,
  user_id uuid not null references public.profiles(id) on delete cascade,
  role text not null default 'receptionist' check (role in ('receptionist', 'manager')),
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  unique (gym_id, user_id)
);

-- -----------------------------------------------------------------------------
-- 4. FEED: POSTS, REAÇÕES, COMENTÁRIOS (com Mensagens em Destaque)
-- -----------------------------------------------------------------------------
create table if not exists public.posts (
  id uuid primary key default gen_random_uuid(),
  author_id uuid not null references public.profiles(id) on delete cascade,
  city text not null default 'São Paulo, SP',
  title text not null default '',
  story text not null,
  image_url text,
  category_badge text not null default 'Aula Experimental',
  secondary_badge text,
  cta_label text not null default 'Quero ir com você!',
  cta_style text not null default 'purple' check (cta_style in ('purple', 'gold')),
  gym_id uuid references public.partner_gyms(id) on delete set null,
  is_featured boolean not null default false,
  reactions_count integer not null default 0,
  comments_count integer not null default 0,
  created_at timestamptz not null default now()
);

create index if not exists idx_posts_city_created
  on public.posts (city, created_at desc);

create table if not exists public.post_reactions (
  post_id uuid not null references public.posts(id) on delete cascade,
  user_id uuid not null references public.profiles(id) on delete cascade,
  reaction_type text not null default 'heart' check (reaction_type in ('heart', 'hug', 'sad', 'cheer')),
  created_at timestamptz not null default now(),
  primary key (post_id, user_id)
);

create table if not exists public.post_comments (
  id uuid primary key default gen_random_uuid(),
  post_id uuid not null references public.posts(id) on delete cascade,
  author_id uuid not null references public.profiles(id) on delete cascade,
  body text not null,
  likes_count integer not null default 0,
  is_highlighted boolean not null default false,
  created_at timestamptz not null default now()
);

create index if not exists idx_post_comments_post
  on public.post_comments (post_id, created_at desc);

-- Triggers de contadores de reações e comentários
create or replace function public.sync_post_reactions_count()
returns trigger language plpgsql security definer set search_path = public as $$
declare target_post uuid;
begin
  target_post := coalesce(new.post_id, old.post_id);
  update public.posts
     set reactions_count = (select count(*) from public.post_reactions where post_id = target_post)
   where id = target_post;
  return null;
end; $$;

drop trigger if exists trg_sync_reactions on public.post_reactions;
create trigger trg_sync_reactions
  after insert or delete on public.post_reactions
  for each row execute function public.sync_post_reactions_count();

create or replace function public.sync_post_comments_count()
returns trigger language plpgsql security definer set search_path = public as $$
declare target_post uuid;
begin
  target_post := coalesce(new.post_id, old.post_id);
  update public.posts
     set comments_count = (select count(*) from public.post_comments where post_id = target_post)
   where id = target_post;
  return null;
end; $$;

drop trigger if exists trg_sync_comments on public.post_comments;
create trigger trg_sync_comments
  after insert or delete on public.post_comments
  for each row execute function public.sync_post_comments_count();

-- -----------------------------------------------------------------------------
-- 5. GALERIA, DEPOIMENTOS ("Pessoas que Ajudei") & CONQUISTAS
-- -----------------------------------------------------------------------------
create table if not exists public.gallery_photos (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  image_url text not null,
  caption text not null default '',
  created_at timestamptz not null default now()
);

create table if not exists public.help_testimonials (
  id uuid primary key default gen_random_uuid(),
  angel_id uuid not null references public.profiles(id) on delete cascade,
  requester_id uuid references public.profiles(id) on delete set null,
  requester_name text not null,
  tag text not null default 'Treino & Suporte',
  gym_name text not null default 'Academia Parceira',
  photo_url text,
  message text not null,
  rating integer not null default 5 check (rating between 1 and 5),
  likes_count integer not null default 0,
  is_highlighted boolean not null default false,
  created_at timestamptz not null default now()
);

create or replace function public.sync_angel_rating()
returns trigger language plpgsql security definer set search_path = public as $$
declare target_angel uuid;
begin
  target_angel := coalesce(new.angel_id, old.angel_id);
  update public.profiles p
     set rating_count = stats.cnt,
         rating_avg = stats.avg_rating,
         people_helped_count = greatest(p.people_helped_count, stats.cnt)
    from (
      select count(*)::int as cnt, coalesce(round(avg(rating)::numeric, 2), 0.0) as avg_rating
        from public.help_testimonials
       where angel_id = target_angel
    ) stats
   where p.id = target_angel;
  return null;
end; $$;

drop trigger if exists trg_sync_angel_rating on public.help_testimonials;
create trigger trg_sync_angel_rating
  after insert or update or delete on public.help_testimonials
  for each row execute function public.sync_angel_rating();

create table if not exists public.achievements (
  id uuid primary key default gen_random_uuid(),
  slug text not null unique,
  title text not null,
  description text not null,
  icon_key text not null,
  points integer not null default 10
);

create table if not exists public.user_achievements (
  user_id uuid not null references public.profiles(id) on delete cascade,
  achievement_id uuid not null references public.achievements(id) on delete cascade,
  unlocked_at timestamptz not null default now(),
  primary key (user_id, achievement_id)
);

-- -----------------------------------------------------------------------------
-- 6. CHAT PRIVADO & ENCONTROS (com Endereço + Localização Opcional)
-- -----------------------------------------------------------------------------
create table if not exists public.conversations (
  id uuid primary key default gen_random_uuid(),
  participant_a uuid not null references public.profiles(id) on delete cascade,
  participant_b uuid not null references public.profiles(id) on delete cascade,
  last_message text not null default '',
  last_message_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  unique (participant_a, participant_b)
);

create table if not exists public.messages (
  id uuid primary key default gen_random_uuid(),
  conversation_id uuid not null references public.conversations(id) on delete cascade,
  sender_id uuid not null references public.profiles(id) on delete cascade,
  body text not null,
  message_type text not null default 'text' check (message_type in ('text', 'gift', 'meetup_invite')),
  metadata jsonb not null default '{}'::jsonb,
  is_read boolean not null default false,
  created_at timestamptz not null default now()
);

create index if not exists idx_messages_conversation
  on public.messages (conversation_id, created_at asc);

create table if not exists public.meetups (
  id uuid primary key default gen_random_uuid(),
  requester_id uuid not null references public.profiles(id) on delete cascade,
  angel_id uuid not null references public.profiles(id) on delete cascade,
  gym_id uuid references public.partner_gyms(id) on delete set null,
  post_id uuid references public.posts(id) on delete set null,
  gym_name_manual text not null default '',
  gym_address text not null default '',
  location_lat double precision,
  location_lng double precision,
  share_location boolean not null default false,
  scheduled_at timestamptz not null,
  checkin_code text not null default lpad(floor(random() * 1000000)::text, 6, '0'),
  status text not null default 'scheduled' check (status in ('scheduled', 'checked_in', 'completed', 'cancelled')),
  requester_confirmed_at timestamptz,
  angel_confirmed_at timestamptz,
  reminder_sent_at timestamptz,
  created_at timestamptz not null default now()
);

-- -----------------------------------------------------------------------------
-- 7. PRESENTES DIGITAIS, INSTITUIÇÕES & DOAÇÕES (Mercado Pago Pix)
-- -----------------------------------------------------------------------------
create table if not exists public.digital_gifts (
  id uuid primary key default gen_random_uuid(),
  slug text not null unique,
  name text not null,
  description text not null,
  price_cents integer not null check (price_cents > 0),
  recipient_share_pct integer not null default 10 check (recipient_share_pct between 0 and 100),
  icon_key text not null,
  is_active boolean not null default true
);

create table if not exists public.institutions (
  id uuid primary key default gen_random_uuid(),
  name text not null unique,
  description text not null,
  city text not null default 'São Paulo, SP',
  logo_url text,
  is_active boolean not null default true
);

create table if not exists public.donations (
  id uuid primary key default gen_random_uuid(),
  donor_id uuid not null references public.profiles(id) on delete cascade,
  recipient_id uuid references public.profiles(id) on delete set null,
  institution_id uuid references public.institutions(id) on delete set null,
  gift_id uuid references public.digital_gifts(id) on delete set null,
  amount_cents integer not null check (amount_cents >= 100),
  recipient_share_cents integer not null default 0,
  message text not null default '',
  mp_payment_id text unique,
  mp_status text not null default 'pending' check (mp_status in ('pending', 'approved', 'rejected', 'cancelled', 'expired')),
  pix_qr_code text,
  pix_qr_code_base64 text,
  pix_expires_at timestamptz,
  paid_at timestamptz,
  created_at timestamptz not null default now()
);

-- -----------------------------------------------------------------------------
-- 8. ASSINATURA PREMIUM (Mercado Pago Recorrente) & BILHETE DIGITAL QR CODE
-- -----------------------------------------------------------------------------
create table if not exists public.subscription_plans (
  id uuid primary key default gen_random_uuid(),
  slug text not null unique,
  name text not null,
  price_cents integer not null check (price_cents > 0),
  billing_interval text not null default 'month' check (billing_interval in ('month', 'year')),
  mp_preapproval_plan_id text,
  description text not null default '',
  benefits text[] not null default array[]::text[],
  is_active boolean not null default true
);

create table if not exists public.subscriptions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  plan_id uuid not null references public.subscription_plans(id) on delete restrict,
  mp_preapproval_id text unique,
  status text not null default 'pending' check (status in ('pending', 'authorized', 'paused', 'cancelled')),
  current_period_start timestamptz,
  current_period_end timestamptz,
  next_billing_date timestamptz,
  last_payment_status text,
  auto_renew boolean not null default true,
  cancelled_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists idx_subscriptions_user_status
  on public.subscriptions (user_id, status);

-- REGRA DE OURO: 1 uso por academia por mês civil ('YYYY-MM')
create table if not exists public.gym_pass_redemptions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  subscription_id uuid not null references public.subscriptions(id) on delete cascade,
  gym_id uuid not null references public.partner_gyms(id) on delete cascade,
  billing_month text not null default public.current_billing_month(),
  token_hash text not null unique,
  short_code text not null,
  status text not null default 'issued' check (status in ('issued', 'redeemed', 'expired', 'revoked')),
  issued_at timestamptz not null default now(),
  expires_at timestamptz not null,
  redeemed_at timestamptz,
  validated_by_staff_id uuid references public.profiles(id) on delete set null
);

-- Índice único parcial: impede dois resgates aprovados no mesmo mês na mesma academia
create unique index if not exists uniq_gym_pass_redeemed_per_month
  on public.gym_pass_redemptions (user_id, gym_id, billing_month)
  where status = 'redeemed';

create index if not exists idx_gym_pass_short_code
  on public.gym_pass_redemptions (short_code);

-- Sincroniza flag is_premium_active no perfil
create or replace function public.sync_profile_premium_flag()
returns trigger language plpgsql security definer set search_path = public as $$
begin
  update public.profiles p
     set is_premium_active = exists (
       select 1 from public.subscriptions s
        where s.user_id = coalesce(new.user_id, old.user_id)
          and s.status = 'authorized'
          and (s.current_period_end is null or s.current_period_end > now())
     ),
     updated_at = now()
   where p.id = coalesce(new.user_id, old.user_id);
  return null;
end; $$;

drop trigger if exists trg_sync_premium_flag on public.subscriptions;
create trigger trg_sync_premium_flag
  after insert or update or delete on public.subscriptions
  for each row execute function public.sync_profile_premium_flag();

-- -----------------------------------------------------------------------------
-- 9. NOTIFICAÇÕES PUSH & CENTRAL IN-APP
-- -----------------------------------------------------------------------------
create table if not exists public.user_push_tokens (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  device_token text not null unique,
  platform text not null default 'android' check (platform in ('android', 'web')),
  is_active boolean not null default true,
  updated_at timestamptz not null default now()
);

create table if not exists public.notifications (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  type text not null check (type in (
    'gym_added', 'gym_removed', 'meetup_scheduled',
    'meetup_reminder', 'gift_received', 'subscription_renewed', 'pass_redeemed'
  )),
  title text not null,
  body text not null,
  data jsonb not null default '{}'::jsonb,
  is_read boolean not null default false,
  push_sent_at timestamptz,
  created_at timestamptz not null default now()
);

create index if not exists idx_notifications_user_created
  on public.notifications (user_id, created_at desc);

-- Trigger 1: Nova academia parceira ou saída de academia notifica todos os Premium ativos
create or replace function public.notify_premium_gym_change()
returns trigger language plpgsql security definer set search_path = public as $$
begin
  if (tg_op = 'INSERT' and new.is_active = true) then
    insert into public.notifications (user_id, type, title, body, data)
    select p.id,
           'gym_added',
           'Nova academia parceira!',
           format('%s em %s agora faz parte do AnjoFit Premium. Aproveite 1 aula grátis este mês!', new.name, new.neighborhood),
           jsonb_build_object('gym_id', new.id, 'gym_name', new.name)
      from public.profiles p
     where p.is_premium_active = true;
  elsif (tg_op = 'UPDATE' and old.is_active = true and new.is_active = false) then
    insert into public.notifications (user_id, type, title, body, data)
    select p.id,
           'gym_removed',
           'Academia saiu da rede parceira',
           format('%s não faz mais parte das academias parceiras do AnjoFit Premium.', new.name),
           jsonb_build_object('gym_id', new.id, 'gym_name', new.name)
      from public.profiles p
     where p.is_premium_active = true;
  elsif (tg_op = 'UPDATE' and old.is_active = false and new.is_active = true) then
    insert into public.notifications (user_id, type, title, body, data)
    select p.id,
           'gym_added',
           'Academia de volta ao AnjoFit!',
           format('%s voltou para a lista de academias parceiras. Seu passe mensal está disponível.', new.name),
           jsonb_build_object('gym_id', new.id, 'gym_name', new.name)
      from public.profiles p
     where p.is_premium_active = true;
  end if;
  return new;
end; $$;

drop trigger if exists trg_notify_gym_change on public.partner_gyms;
create trigger trg_notify_gym_change
  after insert or update of is_active on public.partner_gyms
  for each row execute function public.notify_premium_gym_change();

-- Trigger 2: Encontro agendado notifica Solicitante e Anjo imediatamente
create or replace function public.notify_meetup_scheduled()
returns trigger language plpgsql security definer set search_path = public as $$
declare formatted_time text;
declare place_label text;
begin
  formatted_time := to_char(new.scheduled_at at time zone 'America/Sao_Paulo', 'DD/MM às HH24:MI');
  place_label := coalesce(nullif(new.gym_name_manual, ''), 'Academia selecionada');

  insert into public.notifications (user_id, type, title, body, data)
  values
    (
      new.requester_id,
      'meetup_scheduled',
      'Encontro confirmado!',
      format('Seu treino com seu Anjo em %s está marcado para %s. Código: %s', place_label, formatted_time, new.checkin_code),
      jsonb_build_object('meetup_id', new.id, 'address', new.gym_address, 'lat', new.location_lat, 'lng', new.location_lng, 'share_location', new.share_location)
    ),
    (
      new.angel_id,
      'meetup_scheduled',
      'Novo encontro agendado!',
      format('Você vai acompanhar um treino em %s (%s) no dia %s.', place_label, coalesce(nullif(new.gym_address, ''), 'endereço no chat'), formatted_time),
      jsonb_build_object('meetup_id', new.id, 'address', new.gym_address, 'lat', new.location_lat, 'lng', new.location_lng, 'share_location', new.share_location)
    );
  return new;
end; $$;

drop trigger if exists trg_notify_meetup_scheduled on public.meetups;
create trigger trg_notify_meetup_scheduled
  after insert on public.meetups
  for each row execute function public.notify_meetup_scheduled();

-- Trigger 3: Doação aprovada soma total_received_cents e notifica destinatário
create or replace function public.handle_donation_approved()
returns trigger language plpgsql security definer set search_path = public as $$
begin
  if (new.mp_status = 'approved' and (tg_op = 'INSERT' or old.mp_status <> 'approved')) then
    if new.recipient_id is not null and new.recipient_share_cents > 0 then
      update public.profiles
         set total_received_cents = total_received_cents + new.recipient_share_cents
       where id = new.recipient_id;

      insert into public.notifications (user_id, type, title, body, data)
      values (
        new.recipient_id,
        'gift_received',
        'Você recebeu um presente!',
        'Um Anjo enviou apoio e carinho para a sua jornada no AnjoFit.',
        jsonb_build_object('donation_id', new.id, 'share_cents', new.recipient_share_cents)
      );
    end if;
  end if;
  return new;
end; $$;

drop trigger if exists trg_donation_approved on public.donations;
create trigger trg_donation_approved
  after insert or update of mp_status on public.donations
  for each row execute function public.handle_donation_approved();

-- Função auxiliar para lembretes de encontro (chamar via pg_cron a cada 5 min)
create or replace function public.enqueue_upcoming_meetup_reminders()
returns integer language plpgsql security definer set search_path = public as $$
declare sent_count integer := 0;
declare rec record;
begin
  for rec in
    select m.*
      from public.meetups m
     where m.status = 'scheduled'
       and m.reminder_sent_at is null
       and m.scheduled_at between now() and now() + interval '70 minutes'
  loop
    insert into public.notifications (user_id, type, title, body, data)
    values
      (
        rec.angel_id,
        'meetup_reminder',
        'Lembrete de encontro em breve',
        format('Esteja em %s (%s) às %s.',
          coalesce(nullif(rec.gym_name_manual, ''), 'Academia'),
          coalesce(nullif(rec.gym_address, ''), 'veja o local no app'),
          to_char(rec.scheduled_at at time zone 'America/Sao_Paulo', 'HH24:MI')),
        jsonb_build_object('meetup_id', rec.id, 'address', rec.gym_address, 'lat', rec.location_lat, 'lng', rec.location_lng, 'share_location', rec.share_location)
      ),
      (
        rec.requester_id,
        'meetup_reminder',
        'Seu treino está chegando!',
        format('Seu Anjo estará com você às %s. Código de check-in: %s',
          to_char(rec.scheduled_at at time zone 'America/Sao_Paulo', 'HH24:MI'), rec.checkin_code),
        jsonb_build_object('meetup_id', rec.id)
      );

    update public.meetups set reminder_sent_at = now() where id = rec.id;
    sent_count := sent_count + 1;
  end loop;
  return sent_count;
end; $$;

-- Função para notificar todos os assinantes Premium ativos na virada do mês
create or replace function public.notify_monthly_premium_renewal()
returns integer language plpgsql security definer set search_path = public as $$
declare total_notified integer;
begin
  insert into public.notifications (user_id, type, title, body, data)
  select p.id,
         'subscription_renewed',
         'Seus bilhetes do mês foram renovados!',
         format('Novo ciclo %s aberto! Você tem 1 aula gratuita em cada academia parceira.', public.current_billing_month()),
         jsonb_build_object('billing_month', public.current_billing_month())
    from public.profiles p
   where p.is_premium_active = true;
  get diagnostics total_notified = row_count;
  return total_notified;
end; $$;

-- -----------------------------------------------------------------------------
-- 10. ROW LEVEL SECURITY (RLS)
-- -----------------------------------------------------------------------------
alter table public.profiles enable row level security;
alter table public.partner_gyms enable row level security;
alter table public.gym_staff_roles enable row level security;
alter table public.posts enable row level security;
alter table public.post_reactions enable row level security;
alter table public.post_comments enable row level security;
alter table public.gallery_photos enable row level security;
alter table public.help_testimonials enable row level security;
alter table public.achievements enable row level security;
alter table public.user_achievements enable row level security;
alter table public.conversations enable row level security;
alter table public.messages enable row level security;
alter table public.meetups enable row level security;
alter table public.digital_gifts enable row level security;
alter table public.institutions enable row level security;
alter table public.donations enable row level security;
alter table public.subscription_plans enable row level security;
alter table public.subscriptions enable row level security;
alter table public.gym_pass_redemptions enable row level security;
alter table public.user_push_tokens enable row level security;
alter table public.notifications enable row level security;

-- Leitura pública (Feed aberto)
create policy "profiles_select_public" on public.profiles for select using (true);
create policy "profiles_update_own" on public.profiles for update using (auth.uid() = id);
create policy "profiles_insert_own" on public.profiles for insert with check (auth.uid() = id);

create policy "gyms_select_public" on public.partner_gyms for select using (true);
create policy "gym_staff_select_own" on public.gym_staff_roles for select using (auth.uid() = user_id);

create policy "posts_select_public" on public.posts for select using (true);
create policy "posts_insert_own" on public.posts for insert with check (auth.uid() = author_id);
create policy "posts_update_own" on public.posts for update using (auth.uid() = author_id);
create policy "posts_delete_own" on public.posts for delete using (auth.uid() = author_id);

create policy "reactions_select_public" on public.post_reactions for select using (true);
create policy "reactions_insert_own" on public.post_reactions for insert with check (auth.uid() = user_id);
create policy "reactions_delete_own" on public.post_reactions for delete using (auth.uid() = user_id);

create policy "comments_select_public" on public.post_comments for select using (true);
create policy "comments_insert_auth" on public.post_comments for insert with check (auth.uid() = author_id);
-- Autor do post pode marcar/desmarcar Mensagens em Destaque
create policy "comments_highlight_by_post_author" on public.post_comments for update
  using (exists (select 1 from public.posts p where p.id = post_id and p.author_id = auth.uid()));

create policy "gallery_select_public" on public.gallery_photos for select using (true);
create policy "gallery_insert_own" on public.gallery_photos for insert with check (auth.uid() = user_id);
create policy "gallery_delete_own" on public.gallery_photos for delete using (auth.uid() = user_id);

create policy "testimonials_select_public" on public.help_testimonials for select using (true);
create policy "testimonials_insert_auth" on public.help_testimonials for insert with check (auth.uid() = requester_id);
create policy "testimonials_update_owner" on public.help_testimonials for update using (auth.uid() = angel_id);

create policy "achievements_select_public" on public.achievements for select using (true);
create policy "user_achievements_select_public" on public.user_achievements for select using (true);

create policy "conversations_select_member" on public.conversations for select
  using (auth.uid() = participant_a or auth.uid() = participant_b);
create policy "conversations_insert_member" on public.conversations for insert
  with check (auth.uid() = participant_a or auth.uid() = participant_b);

create policy "messages_select_member" on public.messages for select
  using (exists (
    select 1 from public.conversations c
     where c.id = conversation_id and (c.participant_a = auth.uid() or c.participant_b = auth.uid())
  ));
create policy "messages_insert_member" on public.messages for insert
  with check (sender_id = auth.uid() and exists (
    select 1 from public.conversations c
     where c.id = conversation_id and (c.participant_a = auth.uid() or c.participant_b = auth.uid())
  ));

create policy "meetups_select_member" on public.meetups for select
  using (auth.uid() = requester_id or auth.uid() = angel_id);
create policy "meetups_insert_member" on public.meetups for insert
  with check (auth.uid() = requester_id or auth.uid() = angel_id);
create policy "meetups_update_member" on public.meetups for update
  using (auth.uid() = requester_id or auth.uid() = angel_id);

create policy "gifts_select_public" on public.digital_gifts for select using (is_active = true);
create policy "institutions_select_public" on public.institutions for select using (is_active = true);
create policy "donations_select_own" on public.donations for select
  using (auth.uid() = donor_id or auth.uid() = recipient_id);
-- Escrita/aprovação de donations e subscriptions feita apenas via Edge Function (service_role)

create policy "plans_select_public" on public.subscription_plans for select using (is_active = true);
create policy "subscriptions_select_own" on public.subscriptions for select using (auth.uid() = user_id);
create policy "gym_passes_select_own_or_staff" on public.gym_pass_redemptions for select
  using (
    auth.uid() = user_id or
    exists (select 1 from public.gym_staff_roles s where s.gym_id = gym_pass_redemptions.gym_id and s.user_id = auth.uid() and s.is_active = true)
  );

create policy "push_tokens_all_own" on public.user_push_tokens for all
  using (auth.uid() = user_id) with check (auth.uid() = user_id);

create policy "notifications_select_own" on public.notifications for select using (auth.uid() = user_id);
create policy "notifications_update_own" on public.notifications for update using (auth.uid() = user_id);

-- -----------------------------------------------------------------------------
-- 11. STORAGE BUCKETS (avatars, covers, posts, gallery)
-- -----------------------------------------------------------------------------
insert into storage.buckets (id, name, public) values
  ('avatars', 'avatars', true),
  ('covers', 'covers', true),
  ('posts', 'posts', true),
  ('gallery', 'gallery', true)
on conflict (id) do nothing;

create policy "public_read_media" on storage.objects for select
  using (bucket_id in ('avatars', 'covers', 'posts', 'gallery'));
create policy "auth_upload_own_media" on storage.objects for insert
  with check (auth.role() = 'authenticated' and bucket_id in ('avatars', 'covers', 'posts', 'gallery'));

-- -----------------------------------------------------------------------------
-- 12. DADOS INICIAIS DE CATÁLOGO (Academias, Presentes, Instituição, Plano)
-- -----------------------------------------------------------------------------
insert into public.partner_gyms (name, neighborhood, city, state, address, latitude, longitude, rating_avg, review_count, is_featured, has_free_trial)
values
  ('Forza Fitness', 'Vila Olímpia', 'São Paulo', 'SP', 'Rua Olimpíadas, 205 - Vila Olímpia', -23.5955, -46.6852, 4.9, 342, true, true),
  ('Iron Lion Gym', 'Pinheiros', 'São Paulo', 'SP', 'Rua dos Pinheiros, 610 - Pinheiros', -23.5668, -46.6871, 4.8, 276, true, true),
  ('Evolve Training', 'Moema', 'São Paulo', 'SP', 'Av. Ibirapuera, 2400 - Moema', -23.6012, -46.6659, 4.9, 198, true, true),
  ('Move Wellness', 'Itaim Bibi', 'São Paulo', 'SP', 'Rua Joaquim Floriano, 466 - Itaim Bibi', -23.5844, -46.6789, 4.7, 163, true, true),
  ('Academia Vibe', 'Centro', 'São Paulo', 'SP', 'Av. Paulista, 1000 - Bela Vista', -23.5649, -46.6522, 4.9, 412, false, true)
on conflict do nothing;

insert into public.digital_gifts (slug, name, description, price_cents, recipient_share_pct, icon_key)
values
  ('buque_flores', 'Buquê de Flores', 'Um gesto de carinho e esperança.', 3000, 10, 'bouquet'),
  ('coracao_dourado', 'Coração Dourado', 'Simboliza apoio, força e luz.', 2500, 10, 'golden_heart'),
  ('mensagem_forca', 'Mensagem de Força', 'Palavras que encorajam e transformam.', 2000, 10, 'strength_note')
on conflict (slug) do nothing;

insert into public.institutions (name, description, city)
values
  ('Casa de Esperança', 'Apoia crianças e famílias em situação de vulnerabilidade.', 'São Paulo, SP'),
  ('Instituto Movimento Solidário', 'Incentiva saúde física e acolhimento comunitário.', 'São Paulo, SP')
on conflict (name) do nothing;

insert into public.achievements (slug, title, description, icon_key, points)
values
  ('primeiro_passo', 'Primeiro Passo', 'Publicou sua primeira história no AnjoFit.', 'footprints', 10),
  ('anjo_de_ouro', 'Anjo de Ouro', 'Acompanhou 10 treinos com avaliação acima de 4.8.', 'star', 50),
  ('coracao_generoso', 'Coração Generoso', 'Enviou seu primeiro presente ou doação via Pix.', 'favorite', 25),
  ('constancia_total', 'Constância Total', 'Realizou 5 check-ins verificados em academias parceiras.', 'verified', 40)
on conflict (slug) do nothing;

insert into public.subscription_plans (slug, name, price_cents, billing_interval, description, benefits)
values (
  'premium_monthly',
  'AnjoFit Premium',
  990,
  'month',
  '1 aula gratuita por mês em cada academia parceira com Bilhete Digital QR Code.',
  array[
    '1 aula gratuita por mês em cada academia parceira',
    'Bilhete Digital com QR Code exclusivo para entrada rápida',
    'Renovação mensal automática enquanto ativa',
    'Notificações prioritárias quando novas academias entram ou saem'
  ]
)
on conflict (slug) do nothing;
