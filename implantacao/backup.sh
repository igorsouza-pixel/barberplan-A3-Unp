#!/usr/bin/env bash
# Faz um backup por dia e apaga os antigos. Com o argumento "agora", só faz um backup, sem apagar nada.
set -euo pipefail

pasta="${BACKUP_PASTA:-/backups}"
dias="${BACKUP_DIAS:-14}"
umask 077 # Os arquivos têm dados pessoais: só o administrador do servidor pode ler.

fazer_backup() {
    local destino temporario
    destino="$pasta/barberplan-$(date +%Y-%m-%d-%H%M%S).dump"
    temporario="$destino.incompleto"

    # O arquivo só recebe o nome final depois de completo e conferido.
    if pg_dump --format=custom --file="$temporario" && pg_restore --list "$temporario" > /dev/null; then
        mv "$temporario" "$destino"
        echo "Backup concluído: $destino"
    else
        rm -f "$temporario"
        echo "ERRO: o backup falhou." >&2
        return 1
    fi
}

apagar_antigos() {
    find "$pasta" -name 'barberplan-*.dump' -mtime "+$((dias - 1))" -delete
}

if [ "${1:-}" = "agora" ]; then
    fazer_backup
    exit
fi

# Dá tempo de o sistema criar as tabelas na primeira instalação.
sleep 2m
while true; do
    # Só apaga os antigos depois de um backup novo dar certo.
    if fazer_backup; then
        apagar_antigos
        sleep 24h
    else
        sleep 1h
    fi
done
