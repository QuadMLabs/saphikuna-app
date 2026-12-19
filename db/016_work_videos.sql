-- =====================================================================
-- 016 - Videos de trabajos (colaboraciones) que se muestran en el inicio de la tienda
-- Ejecutar en Supabase > SQL Editor ANTES de abrir "Videos" en el panel. Es repetible.
--
--   - workVideos   : título, ruta del MP4 en el Storage y si se muestra o no
--   - store_videos : vista pública de solo lectura, con los videos visibles
-- =====================================================================

create table if not exists "workVideos" (
    "videoId"   uuid primary key default gen_random_uuid(),
    "title"     text        not null,
    "videoPath" text        not null,
    "visible"   boolean     not null default true,
    "createdAt" timestamptz not null default now()
);

-- La tabla queda cerrada a la API pública; la tienda solo lee la vista
alter table "workVideos" enable row level security;
revoke all on table "workVideos" from anon, authenticated;

create or replace view "store_videos" as
select "title", "videoPath", "createdAt"
from "workVideos"
where "visible"
order by "createdAt" desc;

grant select on "store_videos" to anon;
