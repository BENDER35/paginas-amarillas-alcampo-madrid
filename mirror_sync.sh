#!/bin/bash
# Mirror automático BIDIRECCIONAL GitHub <-> GitLab — Páginas Amarillas de los Alcampo de Madrid
#
# Idea: el clon local actúa de puente. Fetch de ambos remotos; si uno va por
# delante y el otro es su ancestro, se hace fast-forward y se empuja a AMBOS.
# Si hay divergencia real (ambos avanzaron por separado) NO se fuerza nada:
# se avisa y sale con error para resolverlo a mano (git pull / merge).
#
# Uso:     ./mirror_sync.sh            (también: bash mirror_sync.sh --dry-run)
# Auto:    timers systemd de usuario incluidos en systemd/ (ver GUIA_DIDACTICA.md § Mirror)
# Nube:    .github/workflows/mirror-to-gitlab.yml y .gitlab-ci.yml hacen lo mismo con cada push.
set -uo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$DIR" || exit 2
BRANCH="${1:-main}"
DRY="${2:-}"
[ "${1:-}" = "--dry-run" ] && { BRANCH="main"; DRY="--dry-run"; }

log() { echo "[mirror $(date '+%H:%M:%S')] $*"; }

git rev-parse --is-inside-work-tree >/dev/null 2>&1 || { echo "❌ Este directorio no es un clon git."; exit 2; }
for r in github gitlab; do
  git remote get-url "$r" >/dev/null 2>&1 || { echo "❌ Falta el remoto '$r'. Añade: git remote add $r <url>"; exit 2; }
done
if [ -n "$(git status --porcelain)" ]; then
  echo "❌ Hay cambios sin commitear; haz commit antes de sincronizar (no se toca tu trabajo)."
  git status --short; exit 2
fi

# 1) Traer ambas copias
git fetch github "$BRANCH" >/dev/null 2>&1 || { echo "❌ fetch github falló (¿red/token?)"; exit 1; }
git fetch gitlab "$BRANCH" >/dev/null 2>&1 || { echo "❌ fetch gitlab falló (¿red/token?)"; exit 1; }

GITHUB_SHA=$(git rev-parse "github/$BRANCH")
GITLAB_SHA=$(git rev-parse "gitlab/$BRANCH")
LOCAL_SHA=$(git rev-parse "HEAD")

# 2) ¿Divergencia? (ninguno es ancestro del otro y son distintos)
if [ "$GITHUB_SHA" != "$GITLAB_SHA" ] \
   && ! git merge-base --is-ancestor "$GITHUB_SHA" "$GITLAB_SHA" \
   && ! git merge-base --is-ancestor "$GITLAB_SHA" "$GITHUB_SHA"; then
  echo "❌ GitHub y GitLab han divergido en '$BRANCH'. Resuelve a mano:"
  echo "     git fetch --all && git merge github/$BRANCH gitlab/$BRANCH && ./mirror_sync.sh"
  exit 1
fi

# 3) Fast-forward local hasta el más avanzado
git merge --ff-only "$GITHUB_SHA" >/dev/null 2>&1 || true
git merge --ff-only "$GITLAB_SHA" >/dev/null 2>&1 || true
NUEVO_SHA=$(git rev-parse HEAD)

if [ "$NUEVO_SHA" = "$GITHUB_SHA" ] && [ "$NUEVO_SHA" = "$GITLAB_SHA" ]; then
  log "✅ GitHub, GitLab y local ya están en $(git rev-parse --short HEAD) — nada que sincronizar."
  exit 0
fi

log "Local en $(git rev-parse --short HEAD). GitHub: $(git rev-parse --short "$GITHUB_SHA") · GitLab: $(git rev-parse --short "$GITLAB_SHA")"

# 4) Empujar a ambos (sin force: solo fast-forwards, es un mirror seguro)
if [ -n "$DRY" ]; then
  log "(dry-run) se haría: git push github $BRANCH --tags && git push gitlab $BRANCH --tags"
  exit 0
fi
git push github "$BRANCH" >/dev/null 2>&1 && log "✅ $BRANCH → GitHub" || { echo "❌ push a GitHub falló"; exit 1; }
git push gitlab "$BRANCH" >/dev/null 2>&1 && log "✅ $BRANCH → GitLab" || { echo "❌ push a GitLab falló"; exit 1; }
git push github --tags >/dev/null 2>&1 || true
git push gitlab --tags >/dev/null 2>&1 || true
log "🎉 Mirror bidireccional completado en $(git rev-parse --short HEAD)"
