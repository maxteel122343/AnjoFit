# Guia de Configuração — AnjoFit (Supabase + Mercado Pago + Push + Futuro Web React)

Projeto Supabase configurado: **`https://vzcvtrjikhjsznxrrwoh.supabase.co`**

## 1. Banco de Dados (SQL + RLS + Triggers + Storage)
1. Acesse o painel do Supabase → **SQL Editor**.
2. Cole todo o conteúdo de `supabase/schema.sql` e clique em **Run**.
3. Confirme que os buckets `avatars`, `covers`, `posts` e `gallery` foram criados em **Storage**.

## 2. Variáveis de Ambiente no AI Studio (Secrets)
No painel **Secrets** do AI Studio, configure:
- `SUPABASE_URL` = `https://vzcvtrjikhjsznxrrwoh.supabase.co`
- `SUPABASE_ANON_KEY` = *(sua chave `anon public` do painel Settings → API do Supabase)*

> Nunca coloque o `service_role` ou tokens do Mercado Pago no app Android!

## 3. Secrets das Supabase Edge Functions (Mercado Pago + Push)
```bash
supabase secrets set \
  MERCADO_PAGO_ACCESS_TOKEN=APP_USR-SEU_TOKEN_AQUI \
  MERCADO_PAGO_WEBHOOK_SECRET=SEU_WEBHOOK_SECRET \
  FCM_SERVER_PROJECT_ID=seu-projeto-firebase
```

Faça o deploy das funções:
```bash
supabase functions deploy create-pix-payment
supabase functions deploy create-subscription
supabase functions deploy mercadopago-webhook --no-verify-jwt
supabase functions deploy generate-gym-pass
supabase functions deploy validate-gym-pass
```

## 4. Webhooks do Mercado Pago
No painel Developers do Mercado Pago → **Webhooks**:
- URL: `https://vzcvtrjikhjsznxrrwoh.supabase.co/functions/v1/mercadopago-webhook`
- Eventos: `payment`, `subscription_preapproval`, `subscription_authorized_payment`

## 5. Lembretes Automáticos de Encontros e Renovação Mensal (`pg_cron`)
No SQL Editor do Supabase (com extensão `pg_cron` habilitada):
```sql
select cron.schedule(
  'anjofit-meetup-reminders',
  '*/5 * * * *',
  $$ select public.enqueue_upcoming_meetup_reminders(); $$
);

-- Dispara todo dia 1º às 08h (UTC-3 / 11h UTC)
select cron.schedule(
  'anjofit-monthly-renewal',
  '0 11 1 * *',
  $$ select public.notify_monthly_premium_renewal(); $$
);
```

## 6. Como Adicionar um Funcionário Validador de QR Code
```sql
insert into public.gym_staff_roles (gym_id, user_id, role)
values ('ID_DA_ACADEMIA', 'ID_DO_USUARIO', 'receptionist');
```

## 7. Futuro Cliente Web (React)
Para lançar a versão Web PC usando **exatamente o mesmo backend**:
1. Crie um app Vite + React + TypeScript com `@supabase/supabase-js`.
2. Aponte `VITE_SUPABASE_URL` e `VITE_SUPABASE_ANON_KEY` para o mesmo projeto Supabase.
3. Todas as tabelas, políticas RLS, buckets de Storage e Edge Functions (`create-pix-payment`, `create-subscription`, `generate-gym-pass`, `validate-gym-pass`) já funcionam no navegador com CORS configurado.
