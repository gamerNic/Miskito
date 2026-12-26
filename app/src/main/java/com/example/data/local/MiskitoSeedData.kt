package com.example.data.local

/**
 * Vocabulario base documentado del idioma Miskito de Nicaragua (costa Caribe / RACCN / Wangki).
 * Ninguna entrada se marca como verificada por hablante nativo hasta que una persona revisora
 * la valide explícitamente en la aplicación o mediante importación de un diccionario validado.
 */
object MiskitoSeedData {
    val categories = listOf(
        "Todos",
        "Saludos",
        "Pronombres",
        "Familia",
        "Naturaleza",
        "Alimentos",
        "Verbos",
        "Números",
        "Vida diaria"
    )

    private const val DOC_REF = "Vocabulario base documentado (referencia gramatical miskita). Pendiente validación comunitaria."

    val initialEntries: List<DictionaryEntryEntity> = listOf(
        // Saludos y expresiones
        DictionaryEntryEntity(
            miskitoWord = "Naksa",
            spanishTranslation = "Hola / ¿Cómo estás?",
            category = "Saludos",
            partOfSpeech = "Saludo",
            pronunciationGuide = "NAK-sa",
            exampleMiskito = "Naksa, man pain sa?",
            exampleSpanish = "Hola, ¿estás bien?",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Aisabi",
            spanishTranslation = "Adiós / Hasta luego / Nos vemos",
            category = "Saludos",
            partOfSpeech = "Despedida",
            pronunciationGuide = "ai-SA-bi",
            exampleMiskito = "Aisabi, yawan kaikaia ba.",
            exampleSpanish = "Nos vemos luego.",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Tingki pali",
            spanishTranslation = "Muchas gracias",
            category = "Saludos",
            partOfSpeech = "Expresión",
            pronunciationGuide = "TING-ki PA-li",
            exampleMiskito = "Tingki pali, man pain pali sa.",
            exampleSpanish = "Muchas gracias, eres muy amable / bueno.",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Pain pali",
            spanishTranslation = "Muy bien / Muy bueno",
            category = "Saludos",
            partOfSpeech = "Expresión",
            pronunciationGuide = "pain PA-li",
            exampleMiskito = "Yang pain pali sna.",
            exampleSpanish = "Yo estoy muy bien.",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Au",
            spanishTranslation = "Sí",
            category = "Saludos",
            partOfSpeech = "Adverbio",
            pronunciationGuide = "au",
            exampleMiskito = "Au, yang bami sa.",
            exampleSpanish = "Sí, está aquí / así es.",
            validationStatus = ValidationStatus.REFERENCIA_DOCUMENTAL,
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Apia",
            spanishTranslation = "No",
            category = "Saludos",
            partOfSpeech = "Adverbio",
            pronunciationGuide = "A-pia",
            exampleMiskito = "Apia, yang apia sa.",
            exampleSpanish = "No, no soy yo / no es así.",
            sourceNote = DOC_REF
        ),
        // Pronombres
        DictionaryEntryEntity(
            miskitoWord = "Yang",
            spanishTranslation = "Yo",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "yang",
            exampleMiskito = "Yang Bilwi ra sna.",
            exampleSpanish = "Yo estoy en Bilwi (Puerto Cabezas).",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Man",
            spanishTranslation = "Tú / Vos / Usted",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "man",
            exampleMiskito = "Man ania ba wina?",
            exampleSpanish = "¿De dónde eres tú?",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Witin",
            spanishTranslation = "Él / Ella",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "WI-tin",
            exampleMiskito = "Witin miskitu aisaia sa.",
            exampleSpanish = "Él/ella habla miskito.",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yawan",
            spanishTranslation = "Nosotros (inclusivo: tú y yo)",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "YA-wan",
            exampleMiskito = "Yawan wapaia.",
            exampleSpanish = "Vamos juntos (tú y yo / todos nosotros).",
            sourceNote = "En miskito existe distinción entre 'yawan' (inclusivo) y 'yang nani' (exclusivo)."
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yang nani",
            spanishTranslation = "Nosotros (exclusivo: sin incluir al oyente)",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "yang NA-ni",
            exampleMiskito = "Yang nani ra wal.",
            exampleSpanish = "Nosotros (nuestro grupo) estamos aquí.",
            sourceNote = "Se forma con el marcador de plural 'nani'."
        ),
        DictionaryEntryEntity(
            miskitoWord = "Man nani",
            spanishTranslation = "Ustedes / Vosotros",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "man NA-ni",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Witin nani",
            spanishTranslation = "Ellos / Ellas",
            category = "Pronombres",
            partOfSpeech = "Pronombre",
            pronunciationGuide = "WI-tin NA-ni",
            sourceNote = DOC_REF
        ),
        // Familia y personas
        DictionaryEntryEntity(
            miskitoWord = "Waikna",
            spanishTranslation = "Hombre / Esposo",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "WAIK-na",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Mairin",
            spanishTranslation = "Mujer / Esposa",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "MAI-rin",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Aisa",
            spanishTranslation = "Padre / Papá",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "AI-sa",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yapti",
            spanishTranslation = "Madre / Mamá",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "YAP-ti",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Tuktan",
            spanishTranslation = "Niño / Niña",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "TUK-tan",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Luhpia",
            spanishTranslation = "Hijo / Hija",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "LUH-pia",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Muihni",
            spanishTranslation = "Hermano / Hermana (mismo sexo)",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "MUIH-ni",
            sourceNote = "El parentesco miskito distingue hermanos del mismo sexo ('muihni') y de sexo opuesto ('lakri')."
        ),
        DictionaryEntryEntity(
            miskitoWord = "Lakri",
            spanishTranslation = "Hermano / Hermana (sexo opuesto)",
            category = "Familia",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "LAK-ri",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Miskitu",
            spanishTranslation = "Miskito / Persona del pueblo Miskito",
            category = "Familia",
            partOfSpeech = "Sustantivo / Gentilicio",
            pronunciationGuide = "mis-KI-tu",
            sourceNote = DOC_REF
        ),
        // Naturaleza y lugares
        DictionaryEntryEntity(
            miskitoWord = "Li",
            spanishTranslation = "Agua",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "li",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Kabu",
            spanishTranslation = "Mar / Océano",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "KA-bu",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Awala",
            spanishTranslation = "Río",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "a-WA-la",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Dus",
            spanishTranslation = "Árbol / Palo / Madera",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "dus",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yu",
            spanishTranslation = "Sol / Día",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "yu",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Kati",
            spanishTranslation = "Luna / Mes",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "KA-ti",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Pauta",
            spanishTranslation = "Fuego",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "PAU-ta",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Tihmia",
            spanishTranslation = "Noche",
            category = "Naturaleza",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "TIH-mia",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Bilwi",
            spanishTranslation = "Puerto Cabezas (nombre tradicional miskito)",
            category = "Naturaleza",
            partOfSpeech = "Topónimo",
            pronunciationGuide = "BIL-wi",
            dialect = "RACCN",
            sourceNote = "Ciudad principal de la Región Autónoma de la Costa Caribe Norte."
        ),
        DictionaryEntryEntity(
            miskitoWord = "Wangki",
            spanishTranslation = "Río Coco",
            category = "Naturaleza",
            partOfSpeech = "Topónimo",
            pronunciationGuide = "WANG-ki",
            dialect = "Wangki",
            sourceNote = "Río ancestral que une comunidades miskitas en el norte de Nicaragua."
        ),
        // Alimentos y animales
        DictionaryEntryEntity(
            miskitoWord = "Inska",
            spanishTranslation = "Pez / Pescado",
            category = "Alimentos",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "INS-ka",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Bip",
            spanishTranslation = "Vaca / Carne de res",
            category = "Alimentos",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "bip",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Sula",
            spanishTranslation = "Venado",
            category = "Alimentos",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "SU-la",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yul",
            spanishTranslation = "Perro",
            category = "Vida diaria",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "yul",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Pusi",
            spanishTranslation = "Gato",
            category = "Vida diaria",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "PU-si",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Aras",
            spanishTranslation = "Caballo",
            category = "Vida diaria",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "A-ras",
            sourceNote = DOC_REF
        ),
        // Verbos
        DictionaryEntryEntity(
            miskitoWord = "Kaia",
            spanishTranslation = "Ser / Estar",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "KAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Piaia",
            spanishTranslation = "Comer",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "pi-AI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Diaia",
            spanishTranslation = "Beber / Tomar",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "di-AI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Waia",
            spanishTranslation = "Ir",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "WAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Balaia",
            spanishTranslation = "Venir",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "ba-LAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Aisaia",
            spanishTranslation = "Hablar / Decir",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "ai-SAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Kaikaia",
            spanishTranslation = "Ver / Mirar / Conocer",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "kai-KAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Walaia",
            spanishTranslation = "Oír / Escuchar",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "wa-LAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yapaia",
            spanishTranslation = "Dormir",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "ya-PAI-a",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Daukaia",
            spanishTranslation = "Hacer",
            category = "Verbos",
            partOfSpeech = "Verbo",
            pronunciationGuide = "dau-KAI-a",
            sourceNote = DOC_REF
        ),
        // Números
        DictionaryEntryEntity(
            miskitoWord = "Kumi",
            spanishTranslation = "Uno (1)",
            category = "Números",
            partOfSpeech = "Número",
            pronunciationGuide = "KU-mi",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Wal",
            spanishTranslation = "Dos (2)",
            category = "Números",
            partOfSpeech = "Número",
            pronunciationGuide = "wal",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yumpa",
            spanishTranslation = "Tres (3)",
            category = "Números",
            partOfSpeech = "Número",
            pronunciationGuide = "YUM-pa",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Walwal",
            spanishTranslation = "Cuatro (4)",
            category = "Números",
            partOfSpeech = "Número",
            pronunciationGuide = "wal-WAL",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Matsip",
            spanishTranslation = "Cinco (5)",
            category = "Números",
            partOfSpeech = "Número",
            pronunciationGuide = "mat-SIP",
            sourceNote = DOC_REF
        ),
        // Vida diaria
        DictionaryEntryEntity(
            miskitoWord = "Utla",
            spanishTranslation = "Casa",
            category = "Vida diaria",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "UT-la",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Yabal",
            spanishTranslation = "Camino / Sendero",
            category = "Vida diaria",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "YA-bal",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Dawan",
            spanishTranslation = "Dios / Señor / Dueño",
            category = "Vida diaria",
            partOfSpeech = "Sustantivo",
            pronunciationGuide = "DA-wan",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Pain",
            spanishTranslation = "Bien / Bueno / Bonito",
            category = "Vida diaria",
            partOfSpeech = "Adjetivo",
            pronunciationGuide = "pain",
            sourceNote = DOC_REF
        ),
        DictionaryEntryEntity(
            miskitoWord = "Nani",
            spanishTranslation = "Marcador de plural (ej. 'utla nani' = casas)",
            category = "Vida diaria",
            partOfSpeech = "Partícula",
            pronunciationGuide = "NA-ni",
            sourceNote = "Partícula gramatical pospuesta al sustantivo para indicar plural."
        )
    )
}
