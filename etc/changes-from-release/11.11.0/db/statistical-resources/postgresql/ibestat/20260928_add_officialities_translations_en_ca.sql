-- ---------------------------------------------------------------------------------------------------
-- EDATOS-5891 - Revisar las opciones de los campos de las aplicaciones internas para que aparezcan los combos en el idioma por defecto
--
-- Las oficialidados solo tenían traducción en español desde su alta inicial. Se añaden las traducciones
-- en inglés y catalán que faltaban
-- ---------------------------------------------------------------------------------------------------

INSERT INTO TB_LOCALISED_STRINGS (ID, LABEL, LOCALE, INTERNATIONAL_STRING_FK, VERSION)
SELECT nextval('seq_l10nstrs'), 'Official statistic', 'en', o.DESCRIPTION_FK, 1
FROM TB_LIS_STAT_OFFICIALITY o
WHERE o.IDENTIFIER = 'OFFICIAL'
  AND NOT EXISTS (
    SELECT 1 FROM TB_LOCALISED_STRINGS l WHERE l.INTERNATIONAL_STRING_FK = o.DESCRIPTION_FK AND l.LOCALE = 'en'
  );

INSERT INTO TB_LOCALISED_STRINGS (ID, LABEL, LOCALE, INTERNATIONAL_STRING_FK, VERSION)
SELECT nextval('seq_l10nstrs'), 'Estadística oficial', 'ca', o.DESCRIPTION_FK, 1
FROM TB_LIS_STAT_OFFICIALITY o
WHERE o.IDENTIFIER = 'OFFICIAL'
  AND NOT EXISTS (
    SELECT 1 FROM TB_LOCALISED_STRINGS l WHERE l.INTERNATIONAL_STRING_FK = o.DESCRIPTION_FK AND l.LOCALE = 'ca'
  );

INSERT INTO TB_LOCALISED_STRINGS (ID, LABEL, LOCALE, INTERNATIONAL_STRING_FK, VERSION)
SELECT nextval('seq_l10nstrs'), 'Not official statistic', 'en', o.DESCRIPTION_FK, 1
FROM TB_LIS_STAT_OFFICIALITY o
WHERE o.IDENTIFIER = 'NOTOFFICIAL'
  AND NOT EXISTS (
    SELECT 1 FROM TB_LOCALISED_STRINGS l WHERE l.INTERNATIONAL_STRING_FK = o.DESCRIPTION_FK AND l.LOCALE = 'en'
  );

INSERT INTO TB_LOCALISED_STRINGS (ID, LABEL, LOCALE, INTERNATIONAL_STRING_FK, VERSION)
SELECT nextval('seq_l10nstrs'), 'Estadística no oficial', 'ca', o.DESCRIPTION_FK, 1
FROM TB_LIS_STAT_OFFICIALITY o
WHERE o.IDENTIFIER = 'NOTOFFICIAL'
  AND NOT EXISTS (
    SELECT 1 FROM TB_LOCALISED_STRINGS l WHERE l.INTERNATIONAL_STRING_FK = o.DESCRIPTION_FK AND l.LOCALE = 'ca'
  );

COMMIT;
