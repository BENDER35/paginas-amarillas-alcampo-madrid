# Verificación del mirror bidireccional GitHub ↔ GitLab

Fecha: 2026-12-13

- Repo principal: https://github.com/BENDER35/paginas-amarillas-alcampo-madrid
- Espejo: https://gitlab.com/BENDER_5000/paginas-amarillas-alcampo-madrid
- Pruebas locales (Java + .NET): `./tests/probar_todo.sh` → TODAS LAS PRUEBAS PASAN
- GitHub → GitLab (nube): workflow `.github/workflows/mirror-to-gitlab.yml`
  con access token de proyecto de GitLab (scope `write_repository`, secreto
  `GITLAB_TOKEN` en GitHub).
- GitLab → GitHub: job `mirror-a-github` en `.gitlab-ci.yml` (variable
  enmascarada `GITHUB_MIRROR_TOKEN`) + `mirror_sync.sh` local y timer systemd
  cada 10 min en `systemd/`, que propagan en ambos sentidos sin force.
  Nota: si la cuota de CI compartido de GitLab.com está agotada en el mes,
  el job de nube se pausa pero el timer local sigue sincronizando.

- Sentido GitLab→GitHub verificado con un commit empujado solo a GitLab y propagado por mirror_sync.sh / timer systemd.
