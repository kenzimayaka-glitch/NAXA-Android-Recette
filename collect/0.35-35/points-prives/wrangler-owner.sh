#!/usr/bin/env bash
# Préparation locale uniquement. Aucun appel de déploiement distant.
set -euo pipefail
set +x
umask 077
if [ "$#" -ne 2 ]; then
  echo 'Dossier de revue et empreinte indépendante obligatoires.' >&2
  exit 64
fi
case "$1" in /*) ;; *) exit 64 ;; esac
case "$2" in /*) ;; *) exit 64 ;; esac
root="$(cd "$(dirname "$0")" && pwd -P)"
command -v wrangler >/dev/null || { echo 'Wrangler propriétaire absent.' >&2; exit 69; }
command -v python3 >/dev/null
work="$(mktemp -d)"
trap 'rm -rf -- "$work"' EXIT
review_sha="$(cat "$2")"
[[ "$review_sha" =~ ^[0-9a-f]{64}$ ]] || exit 65
cd "$work"
# Do not inherit wrangler credentials, local dotenv files, proxies or telemetry.
env -i PATH="$PATH" HOME="$work" PYTHONUTF8=1 python3 -B "$root/prepare.py" "$1" "$work/package" "$review_sha"
cd "$work/package"
for role in join notice; do
  env -i PATH="$PATH" HOME="$work" CI=true WRANGLER_SEND_METRICS=false WRANGLER_LOG=error \
    wrangler deploy --dry-run --config "wrangler.$role.json" --outdir "$work/bundle-$role" >"$work/$role.log" 2>&1 || {
      echo "Vérification locale Wrangler refusée pour $role" >&2
      exit 1
    }
  test -n "$(find "$work/bundle-$role" -type f -name '*.js' -o -type f -name '*.mjs' | head -1)"
  echo "$role DRY_RUN_ONLY"
done
echo 'Aucune route publiée. Aucune variable de signature modifiée.'
