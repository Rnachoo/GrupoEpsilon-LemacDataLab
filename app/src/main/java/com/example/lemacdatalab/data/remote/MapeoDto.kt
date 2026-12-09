package com.example.lemacdatalab.data.remote

import com.example.lemacdatalab.domain.Catalogos

fun CatalogosDto.aCatalogos(): Catalogos = Catalogos(
    contextosAnimo = contextosAnimo,
    habilidadesDbt = habilidadesDbt,
    tiposEntradaNeuro = tiposEntradaNeuro,
    estrategiasNeuro = estrategiasNeuro,
    resultadosNeuro = resultadosNeuro,
    desencadenantesAdiccion = desencadenantesAdiccion,
    accionesProtectorasAdiccion = accionesProtectorasAdiccion,
    estadosObjetivoAdiccion = estadosObjetivoAdiccion
)
