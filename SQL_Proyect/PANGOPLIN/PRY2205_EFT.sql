/*========
USUARIO PRY2205_3FT 
CASO 1 :SINONIMOS Y PERMISOS A ROLES 
======*/
SHOW USER
--sinonimos publicos
CREATE PUBLIC SYNONYM SYN_CLIENTE FOR PRY2205_EFT.CLIENTE;
CREATE PUBLIC SYNONYM SYN_TARJETA FOR PRY2205_EFT.TARJETA_CLIENTE;
CREATE PUBLIC SYNONYM SYN_PAGO_MENSUAL FOR PRY2205_EFT.PAGO_MENSUAL_TARJETA_CLIENTE;
CREATE PUBLIC SYNONYM SYN_TRANSACCION FOR PRY2205_EFT.TRANSACCION_CLIENTE_TARJERA_CLIENTE;
CREATE PUBLIC SYNONYM SYN_CUOTA FOR PRY2205_EFT.CUOTA_TRANSAC_TARJETA_CLIENTE;

--SINONIMOS PRIVADOS

CREATE SYNONYM SYN_TIPO_CLIENTE FOR TIPO_CLIENTE;
CREATE SYNONYM SYN_PROFESION FOR PROFESION_OFICIO;
CREATE SYNONYM SYN_COMUNA FOR COMUNA;
CREATE SYNONYM SYN_REGION FOR REGION;

--minimo privilegio :permisos al ROL_D 
GRANT SELECT ON CLIENTE     TO PRY2205_ROL_D;
GRANT SELECT ON TARJETA_CLIENTE TO PRY2205_ROL_D;
GRANT SELECT ON PAGO_MENSUAL_TARJETA_CLIENTE  TO PRY2205_ROL_D;
GRANT SELECT ON TRANSACCION_TARJETA_CLIENTE TO PRY2205_ROL_D;
GRANT SELECT ON CUOTA_TRANSAC_TARJETA_CLIENTE TO PRY2205_ROL_D;

/*=====
USUARIO PRY2205_EFT
CASO3.1 - vistas de lectura
=====*/

CREATE OR REPLACE VIEW VW_INFO_CLIENTE_COMPLETA AS
SELECT ROW_NUMBER() OVER (ORDER BY c.numrun)                                   AS nro,
       TO_CHAR(c.numrun, 'FM999G999G999', 'NLS_NUMERIC_CHARACTERS='',.''')
         || '-' || c.dvrun                                                     AS run_cliente,
       INITCAP(TRIM(c.pnombre)) || ' ' || INITCAP(TRIM(c.appaterno))           AS nombre_cliente,
       tc.nombre_tipo_cliente                                                  AS nombre_tipo_cliente,
       NVL(p.nombre_prof_ofic, 'SIN PROFESION')                                AS profesion,
       co.nombre_comuna                                                        AS nombre_comuna,
       r.nombre_region                                                         AS nombre_region,
       CASE WHEN c.cod_tipo_cliente BETWEEN 10 AND 20 THEN 'ALTO INGRESO'
            WHEN c.cod_tipo_cliente = 30               THEN 'MEDIO INGRESO'
            ELSE 'BAJO INGRESO' END                                            AS segmento_ingreso,
       tj.nro_tarjeta                                                          AS numero_tarjeta
FROM SYN_CLIENTE c
JOIN SYN_TIPO_CLIENTE tc ON tc.cod_tipo_cliente = c.cod_tipo_cliente
LEFT JOIN SYN_PROFESION p ON p.cod_prof_ofic = c.cod_prof_ofic
JOIN SYN_COMUNA co ON co.cod_region = c.cod_region
                  AND co.cod_provincia = c.cod_provincia
                  AND co.cod_comuna = c.cod_comuna
JOIN SYN_REGION r ON r.cod_region = c.cod_region
LEFT JOIN (SELECT numrun, MIN(nro_tarjeta) AS nro_tarjeta
           FROM SYN_TARJETA
           GROUP BY numrun) tj ON tj.numrun = c.numrun
ORDER BY nro;

/*=====
Usuario: PRY2205_EFT 
caso 3.2 - plan de ejecucion e indices
====*/


SHOW USER 

EXPLAIN PLAN FOR SELECT * FROM VW_INFO_CLIENTE_COMPLETA;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY);

--INDICES
CREATE INDEX IDX_TARJETA_NUMRUN_NRO ON TARJETA_CLIENTE (NUMRUN, NRO_TARJETA);
CREATE INDEX IDX_CLIENTE_TIPO       ON CLIENTE (COD_TIPO_CLIENTE);
CREATE INDEX IDX_CLIENTE_PROFESION  ON CLIENTE (COD_PROF_OFIC);

EXPLAIN PLAN FOR SELECT * FROM VW_INFO_CLIENTE_COMPLETA;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY);






