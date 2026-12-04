GRANT USAGE ON SCHEMA public TO app_centro;
GRANT SELECT, INSERT, UPDATE, DELETE ON alumno, matricula, calificacion
TO app_centro;
GRANT SELECT, INSERT, UPDATE ON modulo, profesor, imparticion
TO app_centro;
GRANT SELECT ON ciclo TO app_centro;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO app_centro;