-- Copyright 2026 agwlvssainokuni
--
-- Licensed under the Apache License, Version 2.0 (the "License");
-- you may not use this file except in compliance with the License.
-- You may obtain a copy of the License at
--
--     http://www.apache.org/licenses/LICENSE-2.0
--
-- Unless required by applicable law or agreed to in writing, software
-- distributed under the License is distributed on an "AS IS" BASIS,
-- WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
-- See the License for the specific language governing permissions and
-- limitations under the License.

-- 内部DB（PostgreSQL）を対象DB にするときの、読み取りと書き込みのアカウント（README.md）。
-- 内部DB のデータベースの所有者で、そのデータベースに入って psql で流す。何度流しても同じ結果になる。
-- 移行（Flyway）で表を足した後は、流し直す（書き込みのアカウントには、ここに並べた表だけを与える）。
--
-- psql の変数で渡す（値はコマンド行や SQL の文字列の連結に入れない）:
--   reader・reader_password  … .env の MASTERSMITH_TARGET_DB_USERNAME・MASTERSMITH_TARGET_DB_PASSWORD と同じ値
--   writer・writer_password  … .env の MASTERSMITH_TARGET_DB_WRITE_USERNAME・MASTERSMITH_TARGET_DB_WRITE_PASSWORD と同じ値
--                              （書き込みを使わないときは渡さない。そのときは書き込みのアカウントを作らない）
\set ON_ERROR_STOP on

SELECT format('CREATE ROLE %I LOGIN', :'reader')
 WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'reader') \gexec
ALTER ROLE :"reader" WITH LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT PASSWORD :'reader_password';
SELECT format('GRANT CONNECT ON DATABASE %I TO %I', current_database(), :'reader') \gexec
GRANT USAGE ON SCHEMA public TO :"reader";

-- 読み取り: public のすべての表と、後から足す表（DB の上ではハッシュ値のカラムも読める。応答から外すのはロールの権限）。
GRANT SELECT ON ALL TABLES IN SCHEMA public TO :"reader";
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT ON TABLES TO :"reader";

\if :{?writer}
SELECT format('CREATE ROLE %I LOGIN', :'writer')
 WHERE NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = :'writer') \gexec
ALTER ROLE :"writer" WITH LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT PASSWORD :'writer_password';
SELECT format('GRANT CONNECT ON DATABASE %I TO %I', current_database(), :'writer') \gexec
GRANT USAGE ON SCHEMA public TO :"writer";

-- 書き込み: いったんすべて外し、ロールの権限（roles.yaml）と同じ範囲だけを与え直す。後から足す表には与えない。
-- 表の付与を外すと、カラムごとの付与も一緒に外れる。採番は identity のため、sequence の権限は要らない。
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM :"writer";
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM :"writer";
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES FROM :"writer";
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON SEQUENCES FROM :"writer";
-- アプリは書き込みの後に一意・参照の確かめで読むため、すべての表を読めるようにする。
GRANT SELECT ON ALL TABLES IN SCHEMA public TO :"writer";
GRANT INSERT, UPDATE, DELETE
   ON groups, group_members, group_role_assignments, invitations, login_attempt_states,
      permission_settings, refresh_tokens, roles, user_role_assignments, work_role_selections
   TO :"writer";
-- users は行を作らせず・消させず、管理者の印・利用停止・パスワードのハッシュ値を書き換えさせない
-- （最後の有効な管理者を無くす操作を、アプリの守りを通らずに行えないようにする）。
GRANT UPDATE (email, language, theme, font_size, display_name, display_time_zone) ON users TO :"writer";
-- audit_events・flyway_schema_history・dsl_previews・dsl_applied_revisions は読み取りだけ（上の SELECT だけ）。
\endif
