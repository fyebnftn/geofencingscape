-- 1. Neteja prèvia (opcional, si vols substituir les etapes de prova actuals)
-- Substitueix 'etapes' pel nom exacte de la teva taula si fos 'etapa'
TRUNCATE TABLE etapes;

-- 2. Inserció de les 8 etapes de la gimcana (textos en castellà)
INSERT INTO etapes (
    ordre,
    titol,
    subtitol,
    intro_text,
    avis_moto,
    video_url,
    te_enigma_intermig,
    tipus_pregunta,
    pregunta_enigma,
    opcions_json,
    resposta_correcta,
    enigma_desti_seguent,
    pista1,
    pista2,
    latitud,
    longitud,
    radi_metres
) VALUES
-- ETAPA 1: Inici a FIATC (Av. Diagonal, 648) -> Envia cap a Salvà, 55
(
    1,
    '¡Hoy no trabajas!',
    'Etapa 1 · El pistoletazo de salida',
    '¡<b>40</b> años no se cumplen todos los días! De hecho, sólo pasa una vez (vale todos los años es una sola vez pero... tu ya me entiendes) ¡<b>40</b> son <b>40</b>!. Aquí empieza una pequeña aventura, olvídate del trabajo y relájate. Delante de ti tienes un pequeño obsequio. Ábrelo si puedes. ¿Qué código podría ser..? Después ya veremos cómo continúa esto...',
    NULL,
    'videos/01_inici.mp4',
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    'Para saber hacia dónde tienes que arrancar la moto, hay que volver a los orígenes, dónde empezó todo. Una vez que llegues al lugar correcto, la siguiente pista se activará. no olvides esta página o el QR, sino... ¡estás perdida!',
    'Ponte el casco y baja hacia el Poble-sec. La calle lleva el nombre de un poeta catalán.',
    'Destino exacto: Calle de Salvà, 55 (Poble-sec).',
    41.39165,
    2.13785,
    65
),
-- ETAPA 2: Calle de Salvà, 55 -> Envia cap a IES Consell de Cent
(
    2,
    'Calle de Salvà, 55',
    'Etapa 2 · Las raíces',
    'Aquí empezó todo. Risas...Llantos... enfados... y nunca, nunca, nunca... sola. Siempre hay alguien que se acuerda de tí.',
    NULL,
    'videos/02a_familia.mp4',
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    'Las paredes de esta casa guardaron tus primeros años, pero tocaba salir a la calle a hacer piña y aprender a hacerse mayor. <br>Deja la moto aparcada aquí mismo y da un pequeño paseo, el siguiente destino no está muy lejos.<br>\n\nCamina hacia el lugar donde pasaste la adolescencia entre libros y amigos que perduranpara toda la vida.',
    'Está a solo 3 minutos caminando desde Salvà, 55. ¡Piensa en tu antiguo instituto!',
    'Destino exacto: IES Consell de Cent (Calle de la Carrera, 25).',
    41.37338,
    2.16782,
    65
),
-- ETAPA 3: IES Consell de Cent -> Envia cap a UPC Arquitectura Tècnica
(
    3,
    'IES Consell de Cent',
    'Etapa 3 · La adolescencia',
    '¡Los amigos de toda la vida no se olvidan! ¿Qué sería de ti sin ellos?',
    NULL,
    'videos/02b_amics_infancia.mp4',
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    'Dejaste estas aulas para empezar a construir tu futuro, literalmente.\n\nSuma los números de la antigua casa del Poble-sec y réstale los años que cumples hoy. Multiplícalo por 3. Este es el número del portal de una avenida con nombre de médico y científico, donde aprendiste a levantar planos y estructuras. Recuerda tener la esta aplicacón abierta por si ocurre alguna emergencia. a veces ocurren imprevistos!',
    '55 - 40 = 15 → 15 x 3 = 45. Ve en moto hacia la Zona Universitaria (EPSEB - Arquitectura Técnica).',
    'Destino exacto: Av. del Doctor Marañón, 44-50 (UPC - EPSEB).',
    41.37255,
    2.16958,
    65
),
(
    4,
    '⚠️ALERTA⚠️',
    '¡Imprevisto!',
    'Esta zona es muy muy mala... a veces te roban la moto y no la vuelves a ver... otras veces... das una vuelta a la manzana y la encuentras aparcada por ahí mismo. ¡Suerte!',
    NULL,
    NULL,
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    'Busca, busca.. no ha pasado mucho tiempo,, no puede estar muy lejos',
    'Sigue buscando..¿has dado un vuelta a la manzana?¿Quizás... era la otra manzana?',
    'Destino exacto: XXXXXXXXXXXX',
    41.37338,
    2.16782,
    65
),
-- ETAPA 4: UPC Arquitectura Tècnica -> Envia cap a Mojito Club
(
    5,
    'UPC Arquitectura Técnica',
    'Etapa 4 · La Universidad',
    '¡Qué recuerdos de estas aulas! Horas y horas de estudio, de proyectos, de exámenes... y de fiestas.',
    NULL,
    'videos/03_universitat.mp4',
    b'1',
    'RADIO',
    'Examen sorpresa de Arquitectura Tecnica! <br>¿Qué elemento estructural trabaja principalmente a compresión y transmite las cargas de una viga hacia la cimentación?',
    'Tirante de acero|Pilar|Voladizo|Viga de madera',
    'Pilar',
    'Tantos cálculos pedían quemar suela en la pista. Olvídate del Port y de Bikini por hoy, y busca un buen lugar dónde tomar un "cóctel" y bailar salsa hasta que salga el sol. ',
    'Está en el Eixample Esquerre, muy cerca de Rambla Catalunya con Rosselló.',
    'Destino exacto: Mojito Club (Calle del Rosselló, 217).',
    41.38451,
    2.11302,
    75
),
-- ETAPA 5: Mojito Club (amb avís de la moto) -> Envia cap a Calle de la Indústria, 276
(
    6,
    'Mojito Club',
    'Etapa 5 · Noches de salsa',
    'Si hay un buen lugar para bailar salsa, ese es este. ¡Qué noches y qué amaneceres! ',
    NULL,
    'videos/04_amiga_festa.mp4',
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    'Cambiamos la pista de baile por el lugar donde empezaste una nueva vida... ¡y donde dejabas las fiestas a medias para irte a dormir!',
    'A tu primer y único piso de alquiler',
    'Destino exacto: Calle de la Indústria, 276.',
    41.39481,
    2.15735,
    65
),
-- ETAPA 6: Calle de la Indústria, 276 -> Envia cap a Trinxant / Escolàpies Sant Martí
(
    7,
    'Calle de la Indústria, 276',
    'Etapa 6 · Nuestro primer hogar',
    '¡Qué fiestas y qué siestas en este piso! Y no muy lejos... el New.',
    NULL,
    'videos/05a_amics_festes.mp4',
    b'1',
    'TEXT',
    'Cuántos triangulos hay en esta imagen?<img
  class="fit-picture"
  src="/images/enigma_visual.jpg"
  alt="Triangulos" />',
    '',
    '18',
    'De aquel primer piso dimos el salto a nuestra vida actual.<br> Apareció un nuevo integrante de la familia, ¿de 2 se pasó a ser 3! LA vida entera cambió. Dejamos los descansos indeterminados y los planes personales para bolcar la vida en la nueva vida que venía.
    Nuevas amistades para nuevos momentos. Cambiamos el New, Mantras y demás por un nuevo punto neuralgico de reunión. Acércate a allí, hay un montón de cosa nuevas por aprender.',
    'Camina 3 minutos hacia abajo.. de verdad.. no está tan lejos.',
    'Destino exacto: Calle de Rogent (Escolàpies Sant Martí).',
    41.41262,
    2.17955,
    65
),


-- ETAPA 7: Trinxant / Escolàpies Sant Martí -> Envia cap a AIRE Ancient Baths
(
    8,
    'Nuestro barrio, nuestra familia',
    'Etapa 7 · Tu presente',
    'Nueva vida, nuevos amigos, nuevas experiencias. Todo esto ha pasado en nuestro barrio, en nuestra ciudad. ¡Qué suerte tenemos de vivir aquí!',
    NULL,
    'videos/05b_filla_escola.mp4',
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    'Has recorrido tu infancia, tus estudios, tus noches de salsa y nuestro hogar. Ahora toca detener el reloj, cerrar los ojos —¡sin que nadie te despierte a mitad de la siesta!— y <b>sumergirte</b> en el futuro que te espera.\n\nBusca el paseo del pintor malagueño más universal, frente al Parc de la Ciutadella, en el número de los dos patitos.',
    'Ve hacia el barrio del Born, junto al Parc de la Ciutadella. Passeig de Picasso, 22.',
    'Destino exacto: AIRE Ancient Baths (Passeig de Picasso, 22).',
    41.41435,
    2.18235,
    85
),
-- ETAPA 8: Final a AIRE Ancient Baths Barcelona
(
    9,
    'AIRE Ancient Baths Barcelona',
    'Etapa Final · ¡Felices 40!',
    '¡Misión completada! Mira este último vídeo mientras te acercas a la puerta...',
    NULL,
    'videos/06_final.mp4',
    b'0',
    'NONE',
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    NULL,
    41.38672,
    2.18415,
    0
);