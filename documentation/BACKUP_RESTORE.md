# PostgreSQL Backup & Restore Procedure

## Backup
```bash
pg_dump -h localhost -U mehraab -d Ecommerce_Project -n ecommerce_backend -F c -f mehraab_backup_$(date +%F).dump
```

## Restore
```bash
pg_restore -h localhost -U mehraab -d Ecommerce_Project --clean --if-exists mehraab_backup_YYYY-MM-DD.dump
```
