set -eu
unset PGHOST PGPORT PGSERVICE PGDATABASE PGUSER PGOPTIONS PGPASSWORD PGUSER PGHOSTADDR
lab="$RUNNER_TEMP/isolated"
export PATH="$(pg_config --bindir):$PATH"
export PGHOST="$lab" PGPORT=56549 PGDATABASE=postgres
umask 077
export PGDATA="$lab/temp-pg"
initdb -D "$PGDATA" --auth-local=trust --auth-host=reject -E UTF8 --locale=C >/dev/null
trap 'pg_ctl -D "$PGDATA" stop -m immediate >/dev/null || true; rm -rf "$PGDATA"' EXIT
pg_ctl -D "$PGDATA" -l "$lab/postgres.log" -o "-k $PGHOST -p $PGPORT -c listen_addresses='' -c plpgsql.check_asserts=on" -w start >/dev/null
psql -X -qAt -v ON_ERROR_STOP=1 -f "$lab/pg.sql" >"$lab/result" 2>"$lab/err" || { grep -Eo 'pg.sql:[0-9]+|sql:[0-9]+|assertion failed|permission denied|syntax error|does not exist' "$lab/err"; exit 1; }
pids=()
for n in 1 2 3 4; do
  psql -X -qAt -v ON_ERROR_STOP=1 -c "set role service_role;select public.synthetic_send(6,4)->>'reference';" >"$lab/ref$n" 2>>"$lab/err" &
  pids+=("$!")
done
for pid in "${pids[@]}"; do wait "$pid"; done
test "$(cat "$lab"/ref[1234] | sort -u | wc -l)" -eq 1
grep -qE '^[a-f0-9-]{36}$' "$lab/ref1"
test "$(psql -X -qAt -c 'select count(*) from public.jobly_direct_receipts;select count(*) from public."Application"' | paste -sd/)" = "4/4"
echo "RPC_OK postgres=$(pg_config --version | cut -d' ' -f2) single=1 bulk=2 closed=1 replay=0 denied=1 staleCV=1 quota=1 concurrent=4:1 receipts=4 rows=4 directPublicRead=0"