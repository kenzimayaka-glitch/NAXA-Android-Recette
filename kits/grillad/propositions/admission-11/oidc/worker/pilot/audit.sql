-- D1 dashboard Console. Only after the schema statements succeeded.
SELECT type,name,sql FROM sqlite_schema WHERE name NOT LIKE 'sqlite_%' AND name NOT GLOB '_cf_*' ORDER BY type,name;
SELECT (SELECT COUNT(*) FROM requests) AS requests,
       (SELECT COUNT(*) FROM challenges) AS challenges,
       (SELECT COUNT(*) FROM proofs) AS proofs,
       (SELECT COUNT(*) FROM checks) AS checks,
       (SELECT COUNT(*) FROM receipts) AS receipts;
PRAGMA foreign_key_check;
PRAGMA quick_check;
