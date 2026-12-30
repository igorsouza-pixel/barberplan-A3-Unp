#!/usr/bin/env bash
# Substitui os dados atuais pelos de um backup. Uso: bash implantacao/restaurar.sh backups/ARQUIVO.dump
set -euo pipefail
cd "$(dirname "$0")/.."

arquivo="${1:-}"
if [ ! -f "$arquivo" ]; then
    echo "Informe um arquivo da pasta backups. Exemplo:" >&2
    echo "  bash implantacao/restaurar.sh backups/barberplan-2027-01-05-030000.dump" >&2
    exit 1
fi

if [ ! -r "$arquivo" ]; then
    echo "Sem permissão para ler o arquivo. Execute o mesmo comando com sudo." >&2
    exit 1
fi

echo "Os dados atuais serão substituídos pelos de: $arquivo"
read -r -p 'Digite RESTAURAR para continuar: ' resposta
if [ "$resposta" != "RESTAURAR" ]; then
    echo "Nada foi alterado."
    exit 1
fi

echo "Guardando os dados atuais antes de substituir..."
docker compose run --rm backup agora

docker compose stop app
# O sistema volta ao ar mesmo se a restauração falhar.
trap 'docker compose start app' EXIT
# Uma única transação: ou restaura tudo, ou não altera nada.
docker compose exec -T banco pg_restore --username=barberplan --dbname=barberplan \
    --clean --if-exists --single-transaction < "$arquivo"
echo "Restauração concluída."
