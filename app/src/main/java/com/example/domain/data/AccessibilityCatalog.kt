package com.example.domain.data

import com.example.domain.model.ElementoDef
import com.example.domain.model.EslabonCadena
import com.example.domain.model.EstadoConformidad
import com.example.domain.model.ModificacionParametro
import com.example.domain.model.OpcionParametro
import com.example.domain.model.ParametroDef
import com.example.domain.model.RangoRegla
import com.example.domain.model.RegionCCAA
import com.example.domain.model.ReglasParametro
import com.example.domain.model.Tipologia

object AccessibilityCatalog {

  val elementosComunes: List<ElementoDef> =
    listOf(
      ElementoDef(
        id = "rampa",
        nombre = "Rampa",
        esComun = true,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "pendiente",
              label = "Pendiente (1:X)",
              unidad = "1:X",
              min = 8f,
              max = 20f,
              step = 1f,
              defaultValue = 12f,
              nota =
                "CTE DB-SUA 4.1.2: máxima 1:12 en interiores. Exteriores: 1:10 si <3m, 1:12 si <6m, 1:8 si <0.5m",
              articulo =
                "Art. 4.1.2.2: Pendiente máxima del 12% en tramos de hasta 3m. Requiere descansos cada 9m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(12f, 99f),
                  amarillo = RangoRegla(10f, 11f),
                  rojo = RangoRegla(1f, 9f),
                ),
            ),
            ParametroDef.Slider(
              id = "ancho",
              label = "Ancho libre",
              unidad = "cm",
              min = 80f,
              max = 200f,
              step = 5f,
              defaultValue = 120f,
              nota = "CTE DB-SUA 4.1.2: mínimo 120 cm en uso público, 100 cm en viviendas",
              articulo = "Art. 4.1.2.3: Ancho mínimo 1,20 m en edificios de uso público.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(120f, 999f),
                  amarillo = RangoRegla(100f, 119f),
                  rojo = RangoRegla(0f, 99f),
                ),
            ),
            ParametroDef.Select(
              id = "pasamanos",
              label = "Pasamanos",
              opciones =
                listOf(
                  OpcionParametro("doble", "Doble altura 75+95 cm", EstadoConformidad.VERDE),
                  OpcionParametro("simple", "Simple a 95 cm", EstadoConformidad.AMARILLO),
                  OpcionParametro("ninguno", "Sin pasamanos", EstadoConformidad.ROJO),
                ),
              nota =
                "CTE DB-SUA 4.1.2: pasamanos continuo en ambos lados, 90-110 cm, sobresale 30 cm al inicio y final",
              articulo = "Art. 4.1.2.4: Pasamanos continuo a 90-110 cm en ambos lados.",
            ),
            ParametroDef.Slider(
              id = "descanso",
              label = "Descanso intermedio",
              unidad = "m",
              min = 0f,
              max = 15f,
              step = 0.5f,
              defaultValue = 9f,
              nota = "CTE DB-SUA: obligatorio cada 9 m de longitud, dimensión mínima 150×150 cm",
              articulo = "Art. 4.1.2.5: Descansos cada 9 m de longitud horizontal.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(0f, 9f),
                  amarillo = RangoRegla(9.1f, 12f),
                  rojo = RangoRegla(12.1f, 99f),
                ),
            ),
          ),
      ),
      ElementoDef(
        id = "puerta",
        nombre = "Puerta",
        esComun = true,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "ancho_libre",
              label = "Ancho libre",
              unidad = "cm",
              min = 70f,
              max = 150f,
              step = 5f,
              defaultValue = 90f,
              nota = "CTE DB-SUA 4.2.1: mínimo 80 cm uso público, 90 cm puertas principales vivienda",
              articulo = "Art. 4.2.1.2: Ancho libre mínimo 0,80 m. Se mide con puerta abierta 90°.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(90f, 999f),
                  amarillo = RangoRegla(80f, 89f),
                  rojo = RangoRegla(0f, 79f),
                ),
            ),
            ParametroDef.Slider(
              id = "fuerza",
              label = "Fuerza apertura",
              unidad = "N",
              min = 10f,
              max = 50f,
              step = 1f,
              defaultValue = 25f,
              nota = "UNE 170001: máximo 25 N en puerta principal, 30 N en interiores",
              articulo = "Art. 4.2.1.4: Fuerza de apertura máxima 25 N (2,5 kg).",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(0f, 25f),
                  amarillo = RangoRegla(26f, 35f),
                  rojo = RangoRegla(36f, 999f),
                ),
            ),
            ParametroDef.Select(
              id = "manija",
              label = "Tipo de manija",
              opciones =
                listOf(
                  OpcionParametro("palanca", "Palanca", EstadoConformidad.VERDE),
                  OpcionParametro("pulsador", "Automática", EstadoConformidad.VERDE),
                  OpcionParametro("perilla", "Perilla redonda", EstadoConformidad.ROJO),
                ),
              nota = "UNE 170001: manijas de palanca o pulsador. Perillas inaccesibles para artritis",
              articulo = "Art. 4.2.1.4: Manijas de fácil manipulación, preferentemente de palanca.",
            ),
            ParametroDef.Slider(
              id = "maniobra",
              label = "Espacio maniobra lateral",
              unidad = "cm",
              min = 30f,
              max = 80f,
              step = 5f,
              defaultValue = 60f,
              nota = "CTE DB-SUA: mínimo 60 cm al lado de bisagra, 45 cm si corredera",
              articulo = "Art. 4.2.1.3: Espacio de maniobra lateral mínimo 0,60 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(60f, 999f),
                  amarillo = RangoRegla(45f, 59f),
                  rojo = RangoRegla(0f, 44f),
                ),
            ),
          ),
      ),
      ElementoDef(
        id = "ascensor",
        nombre = "Ascensor",
        esComun = true,
        parametros =
          listOf(
            ParametroDef.Select(
              id = "cabina",
              label = "Dimensiones cabina",
              opciones =
                listOf(
                  OpcionParametro("110x140", "110 × 140 cm (giro completo)", EstadoConformidad.VERDE),
                  OpcionParametro("100x125", "100 × 125 cm (limitado)", EstadoConformidad.AMARILLO),
                  OpcionParametro("menor", "Menor", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.3.2: cabina mínima 110 × 140 cm en edificios nuevos",
              articulo = "Art. 4.3.2.1: Cabina mínima 1,10 × 1,40 m.",
            ),
            ParametroDef.Slider(
              id = "puerta_asc",
              label = "Ancho puerta cabina",
              unidad = "cm",
              min = 70f,
              max = 120f,
              step = 5f,
              defaultValue = 80f,
              nota = "CTE DB-SUA: mínimo 80 cm de ancho libre",
              articulo = "Art. 4.3.2.2: Puerta de cabina con ancho libre mínimo 0,80 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(80f, 999f),
                  amarillo = RangoRegla(70f, 79f),
                  rojo = RangoRegla(0f, 69f),
                ),
            ),
            ParametroDef.Slider(
              id = "botonera",
              label = "Altura botonera",
              unidad = "cm",
              min = 70f,
              max = 150f,
              step = 5f,
              defaultValue = 105f,
              nota = "CTE DB-SUA 4.3.3: botones entre 80 y 120 cm, con Braille y contraste",
              articulo = "Art. 4.3.3.2: Botonera entre 0,80 y 1,20 m con relieve Braille.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(80f, 120f),
                  amarillo = RangoRegla(70f, 130f),
                  rojo = RangoRegla(0f, 69f, 131f, 999f),
                ),
            ),
            ParametroDef.Select(
              id = "senalizacion",
              label = "Señalización",
              opciones =
                listOf(
                  OpcionParametro(
                    "completa",
                    "Visual + acústica de llegada",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("visual", "Solo visual de planta", EstadoConformidad.AMARILLO),
                  OpcionParametro("ninguna", "Sin señalización", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.3.3: obligatorio indicador visual y aviso acústico",
              articulo = "Art. 4.3.3.3: Indicador visual de planta y aviso acústico de llegada.",
            ),
          ),
      ),
      ElementoDef(
        id = "itinerario",
        nombre = "Itinerario",
        esComun = true,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "ancho_pasillo",
              label = "Ancho pasillo",
              unidad = "cm",
              min = 80f,
              max = 200f,
              step = 5f,
              defaultValue = 120f,
              nota = "CTE DB-SUA 4.1.1: mínimo 120 cm uso público, 100 cm viviendas",
              articulo = "Art. 4.1.1: Ancho mínimo libre 1,20 m en itinerarios de uso público.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(120f, 999f),
                  amarillo = RangoRegla(100f, 119f),
                  rojo = RangoRegla(0f, 99f),
                ),
            ),
            ParametroDef.Slider(
              id = "giro",
              label = "Espacio de giro",
              unidad = "cm",
              min = 100f,
              max = 200f,
              step = 5f,
              defaultValue = 150f,
              nota = "CTE DB-SUA 4.1.1: círculo de giro 150 cm de diámetro",
              articulo = "Art. 4.1.1: Espacio de giro de 1,50 m de diámetro.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(150f, 999f),
                  amarillo = RangoRegla(120f, 149f),
                  rojo = RangoRegla(0f, 119f),
                ),
            ),
            ParametroDef.Select(
              id = "suelo",
              label = "Pavimento",
              opciones =
                listOf(
                  OpcionParametro(
                    "antideslizante",
                    "Antideslizante R11 o superior",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("liso", "Liso no resbaladizo", EstadoConformidad.AMARILLO),
                  OpcionParametro("resbaladizo", "Resbaladizo o irregular", EstadoConformidad.ROJO),
                ),
              nota =
                "CTE DB-SUA 4.1.1: antideslizante clase 3 en zonas húmedas. Sin desniveles >0.5 cm",
              articulo = "Art. 4.1.1: Pavimento antideslizante. Desniveles ≤0,5 cm biselados.",
            ),
          ),
      ),
    )

  private val elementosResidencial: List<ElementoDef> =
    listOf(
      ElementoDef(
        id = "aseo",
        nombre = "Aseo accesible",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "espacio_giro",
              label = "Espacio giro libre",
              unidad = "cm",
              min = 100f,
              max = 200f,
              step = 5f,
              defaultValue = 150f,
              nota = "RD 505/2007: círculo de giro 150 cm dentro del aseo",
              articulo = "Art. 5.2: Espacio de giro de 1,50 m de diámetro libre de obstáculos.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(150f, 999f),
                  amarillo = RangoRegla(120f, 149f),
                  rojo = RangoRegla(0f, 119f),
                ),
            ),
            ParametroDef.Slider(
              id = "inodoro_lateral",
              label = "Espacio lateral inodoro",
              unidad = "cm",
              min = 50f,
              max = 100f,
              step = 5f,
              defaultValue = 80f,
              nota = "CTE DB-SUA 4.5.2: mínimo 80 cm para transferencia desde silla",
              articulo = "Art. 4.5.2.2: Espacio libre lateral mínimo 0,80 m junto al inodoro.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(80f, 999f),
                  amarillo = RangoRegla(60f, 79f),
                  rojo = RangoRegla(0f, 59f),
                ),
            ),
            ParametroDef.Select(
              id = "barras",
              label = "Barras de apoyo",
              opciones =
                listOf(
                  OpcionParametro(
                    "lateral_abatible",
                    "Lateral abatible + fija opuesta",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "solo_fijas",
                    "Solo fijas en ambas paredes",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("ninguna", "Sin barras", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.5.2: Ø3-4 cm, separadas 4-5 cm de pared, altura 70-80 cm",
              articulo = "Art. 4.5.2.4: Barras Ø 3-4 cm, separadas 4-5 cm, altura 70-80 cm.",
            ),
            ParametroDef.Select(
              id = "lavabo",
              label = "Lavabo",
              opciones =
                listOf(
                  OpcionParametro(
                    "suspendido",
                    "Suspendido (espacio rodillas)",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("pedestal", "Con pedestal", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.5.2: suspendido a 80 cm, espacio inferior 70×60×50 cm",
              articulo = "Art. 4.5.2.3: Lavabo suspendido con espacio libre inferior.",
            ),
          ),
      ),
      ElementoDef(
        id = "cocina",
        nombre = "Cocina adaptable",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "encimera",
              label = "Altura encimera",
              unidad = "cm",
              min = 70f,
              max = 100f,
              step = 1f,
              defaultValue = 85f,
              nota = "UNE 170001: altura máxima 85 cm desde silla de ruedas",
              articulo = "Art. 4.6.2: Encimera a altura máxima 0,85 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(0f, 85f),
                  amarillo = RangoRegla(86f, 90f),
                  rojo = RangoRegla(91f, 999f),
                ),
            ),
            ParametroDef.Slider(
              id = "espacio",
              label = "Espacio inferior",
              unidad = "cm",
              min = 40f,
              max = 80f,
              step = 1f,
              defaultValue = 70f,
              nota = "CTE DB-SUA 4.6: bajo fregadero y placa, 70 alto × 60 ancho × 50 fondo",
              articulo =
                "Art. 4.6.3: Espacio libre inferior 0,70 m alto × 0,60 m ancho × 0,50 m fondo.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(70f, 999f),
                  amarillo = RangoRegla(60f, 69f),
                  rojo = RangoRegla(0f, 59f),
                ),
            ),
            ParametroDef.Slider(
              id = "giro_cocina",
              label = "Espacio giro cocina",
              unidad = "cm",
              min = 100f,
              max = 200f,
              step = 5f,
              defaultValue = 150f,
              nota = "CTE DB-SUA 4.6: círculo de giro 150 cm en centro de cocina",
              articulo = "Art. 4.6.1: Espacio de giro de 1,50 m de diámetro.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(150f, 999f),
                  amarillo = RangoRegla(120f, 149f),
                  rojo = RangoRegla(0f, 119f),
                ),
            ),
          ),
      ),
      ElementoDef(
        id = "dormitorio",
        nombre = "Dormitorio",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "ancho_puerta",
              label = "Ancho puerta dormitorio",
              unidad = "cm",
              min = 70f,
              max = 120f,
              step = 5f,
              defaultValue = 90f,
              nota = "CTE DB-SUA 4.7: mínimo 80 cm, recomendado 90 cm",
              articulo = "Art. 4.7.1: Puerta de dormitorio con ancho libre mínimo 0,80 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(90f, 999f),
                  amarillo = RangoRegla(80f, 89f),
                  rojo = RangoRegla(0f, 79f),
                ),
            ),
            ParametroDef.Slider(
              id = "espacio_cama",
              label = "Espacio lateral cama",
              unidad = "cm",
              min = 60f,
              max = 120f,
              step = 5f,
              defaultValue = 90f,
              nota = "UNE 170001: mínimo 90 cm para transferencia desde silla",
              articulo = "Art. 4.7.2: Espacio libre lateral mínimo 0,90 m junto a la cama.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(90f, 999f),
                  amarillo = RangoRegla(70f, 89f),
                  rojo = RangoRegla(0f, 69f),
                ),
            ),
          ),
      ),
    )

  private val elementosDeportivo: List<ElementoDef> =
    listOf(
      ElementoDef(
        id = "graderia",
        nombre = "Gradería",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Select(
              id = "espacio",
              label = "Espacio silla ruedas",
              opciones =
                listOf(
                  OpcionParametro(
                    "90x140",
                    "90 × 140 cm (con acompañante)",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("90x90", "90 × 90 cm (solo silla)", EstadoConformidad.AMARILLO),
                  OpcionParametro("menor", "Menor", EstadoConformidad.ROJO),
                ),
              nota = "RD 505/2007: 90×140 cm con acompañante. Mínimo 1% del aforo",
              articulo = "Art. 5.2: Espacios de 0,90 × 1,40 m. Mínimo 1% del aforo.",
            ),
            ParametroDef.Select(
              id = "integracion",
              label = "Integración",
              opciones =
                listOf(
                  OpcionParametro(
                    "distribuido",
                    "Distribuidos en varias alturas",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "zona_unica",
                    "Todos en zona única",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("aislado", "Aislados/segregados", EstadoConformidad.ROJO),
                ),
              nota = "RD 505/2007: integrados con espectadores, no segregados",
              articulo = "Art. 5.2: Distribuidos e integrados con el resto de espectadores.",
            ),
            ParametroDef.Select(
              id = "linea_vision",
              label = "Línea de visión",
              opciones =
                listOf(
                  OpcionParametro(
                    "despejada",
                    "Despejada (escalón <15 cm)",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "parcial",
                    "Parcial (barrera <30 cm)",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("obstruida", "Obstruida", EstadoConformidad.ROJO),
                ),
              nota = "RD 505/2007: barrera visual máxima 30 cm",
              articulo = "Art. 5.2: Barrera visual máxima 0,30 m.",
            ),
          ),
      ),
      ElementoDef(
        id = "vestuario",
        nombre = "Vestuario",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "banco",
              label = "Espacio lateral banco",
              unidad = "cm",
              min = 50f,
              max = 120f,
              step = 5f,
              defaultValue = 80f,
              nota = "CTE DB-SUA 4.9: banco 45-50 cm altura, 80 cm espacio lateral",
              articulo = "Art. 4.9.2: Banco con espacio lateral libre mínimo 0,80 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(80f, 999f),
                  amarillo = RangoRegla(60f, 79f),
                  rojo = RangoRegla(0f, 59f),
                ),
            ),
            ParametroDef.Slider(
              id = "taquillas",
              label = "Altura taquillas",
              unidad = "cm",
              min = 60f,
              max = 180f,
              step = 5f,
              defaultValue = 105f,
              nota = "UNE 170001: 5% taquillas entre 90-120 cm",
              articulo = "Art. 4.9.3: Mínimo 5% taquillas accesibles a altura 0,90-1,20 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(90f, 120f),
                  amarillo = RangoRegla(80f, 130f),
                  rojo = RangoRegla(0f, 79f, 131f, 999f),
                ),
            ),
            ParametroDef.Select(
              id = "ducha",
              label = "Ducha vestuario",
              opciones =
                listOf(
                  OpcionParametro("sin_barrera", "A nivel de suelo", EstadoConformidad.VERDE),
                  OpcionParametro("plato_bajo", "Plato bajo (<2 cm)", EstadoConformidad.AMARILLO),
                  OpcionParametro("plato_alto", "Plato alto/escalón", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.9: ducha sin barreras, asiento abatible, barras, suelo R11",
              articulo = "Art. 4.9.4: Ducha accesible sin barreras con asiento y barras.",
            ),
          ),
      ),
      ElementoDef(
        id = "piscina",
        nombre = "Piscina",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Select(
              id = "acceso",
              label = "Acceso al agua",
              opciones =
                listOf(
                  OpcionParametro("cero", "Profundidad cero", EstadoConformidad.VERDE),
                  OpcionParametro("grua", "Grúa elevadora", EstadoConformidad.VERDE),
                  OpcionParametro("rampa", "Rampa 1:12 doble pasamanos", EstadoConformidad.VERDE),
                  OpcionParametro("escalera", "Solo escalera", EstadoConformidad.ROJO),
                ),
              nota = "UNE 170001: al menos un acceso accesible obligatorio",
              articulo = "Art. 8.3: Al menos un acceso accesible a la piscina.",
            ),
            ParametroDef.Select(
              id = "silla_acuatica",
              label = "Silla acuática",
              opciones =
                listOf(
                  OpcionParametro(
                    "disponible",
                    "Disponible en buen estado",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("bajo_demanda", "Bajo demanda", EstadoConformidad.AMARILLO),
                  OpcionParametro("no", "No disponible", EstadoConformidad.ROJO),
                ),
              nota = "UNE 170001: recomendable silla de ruedas acuática",
              articulo = "Art. 8.4: Recomendable disponer de silla acuática.",
            ),
          ),
      ),
      ElementoDef(
        id = "aparcamiento",
        nombre = "Aparcamiento",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "plazas",
              label = "Plazas PMR",
              unidad = "%",
              min = 0f,
              max = 10f,
              step = 0.5f,
              defaultValue = 4f,
              nota = "CTE DB-SUA 4.11: mínimo 1 por cada 33 (≈3%) uso público",
              articulo = "Art. 4.11.2: Mínimo 1 plaza por cada 33 (3%).",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(3f, 999f),
                  amarillo = RangoRegla(1f, 2.9f),
                  rojo = RangoRegla(0f, 0.9f),
                ),
            ),
            ParametroDef.Select(
              id = "dimensiones",
              label = "Dimensiones plaza",
              opciones =
                listOf(
                  OpcionParametro(
                    "350x500",
                    "350 × 500 cm (franja 150 cm)",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "350x450",
                    "350 × 450 cm (franja 100 cm)",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("menor", "Menor", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.11: plaza 350×500 cm con franja lateral 150 cm",
              articulo = "Art. 4.11.3: Plaza de 3,50 × 5,00 m con franja lateral de 1,50 m.",
            ),
            ParametroDef.Select(
              id = "itinerario_aparcamiento",
              label = "Itinerario accesible",
              opciones =
                listOf(
                  OpcionParametro(
                    "si",
                    "Itinerario accesible hasta edificio",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("parcial", "Con barreras menores", EstadoConformidad.AMARILLO),
                  OpcionParametro("no", "Sin itinerario accesible", EstadoConformidad.ROJO),
                ),
              nota = "CTE DB-SUA 4.11: conexión accesible con entrada principal",
              articulo = "Art. 4.11.4: Conectadas mediante itinerario accesible.",
            ),
          ),
      ),
    )

  private val elementosCultural: List<ElementoDef> =
    listOf(
      ElementoDef(
        id = "exhibicion",
        nombre = "Exhibición",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "altura",
              label = "Altura vitrina",
              unidad = "cm",
              min = 80f,
              max = 180f,
              step = 5f,
              defaultValue = 110f,
              nota = "UNE 170001: máximo 120 cm para accesibilidad desde silla",
              articulo = "Art. 7.2: Elementos táctiles a altura máxima 1,20 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(0f, 120f),
                  amarillo = RangoRegla(121f, 135f),
                  rojo = RangoRegla(136f, 999f),
                ),
            ),
            ParametroDef.Slider(
              id = "aproximacion",
              label = "Espacio aproximación",
              unidad = "cm",
              min = 60f,
              max = 150f,
              step = 5f,
              defaultValue = 120f,
              nota = "CTE DB-SUA: mínimo 90×120 cm libres frente a vitrina",
              articulo = "Art. 4.1.1: Espacio aproximación 0,90 × 1,20 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(120f, 999f),
                  amarillo = RangoRegla(90f, 119f),
                  rojo = RangoRegla(0f, 89f),
                ),
            ),
            ParametroDef.Select(
              id = "contraste",
              label = "Contraste cromático",
              opciones =
                listOf(
                  OpcionParametro(
                    "alto",
                    "Ratio ≥ 4.5:1 (texto) / ≥ 3:1 (elementos)",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("medio", "Ratio 3:1 - 4.5:1", EstadoConformidad.AMARILLO),
                  OpcionParametro("bajo", "Ratio < 3:1", EstadoConformidad.ROJO),
                ),
              nota = "UNE 170001: contraste mínimo 3:1 elementos, 4.5:1 texto",
              articulo = "Art. 7.3: Contraste mínimo 3:1 elementos, 4.5:1 texto.",
            ),
          ),
      ),
      ElementoDef(
        id = "senalizacion",
        nombre = "Señalización",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Select(
              id = "mapa_tactil",
              label = "Mapa táctil",
              opciones =
                listOf(
                  OpcionParametro(
                    "disponible",
                    "Disponible 90-110 cm con Braille",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "altura_inadecuada",
                    "Disponible altura incorrecta",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("no", "No disponible", EstadoConformidad.ROJO),
                ),
              nota = "UNE 170001: mapa táctil en entrada, 90-110 cm, con Braille",
              articulo = "Art. 7.4: Mapa táctil en entrada a 0,90-1,10 m con Braille.",
            ),
            ParametroDef.Select(
              id = "bucle",
              label = "Bucle magnético",
              opciones =
                listOf(
                  OpcionParametro(
                    "senalizado",
                    "Sí, señalizado con pictograma",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "no_senalizado",
                    "Sí, sin señalizar",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("no", "No disponible", EstadoConformidad.ROJO),
                ),
              nota =
                "UNE 170001: bucle en mostradores, señalizado con pictograma internacional",
              articulo = "Art. 7.5: Bucle magnético señalizado en mostradores.",
            ),
            ParametroDef.Select(
              id = "lse",
              label = "Lengua de Signos (LSE)",
              opciones =
                listOf(
                  OpcionParametro(
                    "video",
                    "Vídeos con intérprete/avatar",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro(
                    "pictogramas",
                    "Pictogramas y apoyo visual",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("no", "No disponible", EstadoConformidad.ROJO),
                ),
              nota = "Ley 27/2007: administraciones deben garantizar accesibilidad en LSE",
              articulo = "Ley 27/2007 LSE: accesibilidad en Lengua de Signos Española.",
            ),
          ),
      ),
      ElementoDef(
        id = "espectaculos",
        nombre = "Espectáculos",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "plazas_espectaculos",
              label = "Plazas PMR",
              unidad = "%",
              min = 0f,
              max = 10f,
              step = 0.5f,
              defaultValue = 1f,
              nota = "RD 505/2007: mínimo 1% del aforo (mínimo 2 plazas)",
              articulo = "Art. 5.2: Mínimo 1% del aforo para PMR (mínimo 2).",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(1f, 999f),
                  amarillo = RangoRegla(0.5f, 0.9f),
                  rojo = RangoRegla(0f, 0.4f),
                ),
            ),
            ParametroDef.Select(
              id = "subtitulos",
              label = "Sesiones subtituladas",
              opciones =
                listOf(
                  OpcionParametro(
                    "regulares",
                    "Regularmente (mín. 1/semana)",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("ocasionales", "Ocasionalmente", EstadoConformidad.AMARILLO),
                  OpcionParametro("no", "No hay", EstadoConformidad.ROJO),
                ),
              nota = "Ley 27/2007: obligatorio subtitulado para personas sordas",
              articulo = "Ley 27/2007: subtitulado obligatorio en espectáculos.",
            ),
            ParametroDef.Select(
              id = "audiodescripcion",
              label = "Audiodescripción",
              opciones =
                listOf(
                  OpcionParametro("regulares", "Sesiones regulares", EstadoConformidad.VERDE),
                  OpcionParametro(
                    "ocasionales",
                    "Sesiones ocasionales",
                    EstadoConformidad.AMARILLO,
                  ),
                  OpcionParametro("no", "No disponible", EstadoConformidad.ROJO),
                ),
              nota = "Ley 27/2007: obligatoria en espectáculos en vivo y cine",
              articulo = "Ley 27/2007: audiodescripción obligatoria.",
            ),
          ),
      ),
      ElementoDef(
        id = "mostrador",
        nombre = "Mostrador",
        esComun = false,
        parametros =
          listOf(
            ParametroDef.Slider(
              id = "altura_mostrador",
              label = "Altura mostrador",
              unidad = "cm",
              min = 60f,
              max = 120f,
              step = 5f,
              defaultValue = 80f,
              nota = "CTE DB-SUA 4.12: máximo 80 cm, recomendado doble altura 80/110",
              articulo = "Art. 4.12.2: Altura máxima 0,80 m para atención desde silla.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(0f, 80f),
                  amarillo = RangoRegla(81f, 90f),
                  rojo = RangoRegla(91f, 999f),
                ),
            ),
            ParametroDef.Slider(
              id = "aproximacion_mostrador",
              label = "Espacio aproximación",
              unidad = "cm",
              min = 60f,
              max = 150f,
              step = 5f,
              defaultValue = 120f,
              nota = "CTE DB-SUA 4.12: espacio libre 90×120 cm frontal",
              articulo = "Art. 4.12.3: Espacio libre 0,90 × 1,20 m.",
              reglas =
                ReglasParametro(
                  verde = RangoRegla(120f, 999f),
                  amarillo = RangoRegla(90f, 119f),
                  rojo = RangoRegla(0f, 89f),
                ),
            ),
            ParametroDef.Select(
              id = "doble_altura",
              label = "Doble altura",
              opciones =
                listOf(
                  OpcionParametro(
                    "si",
                    "Zona baja 80 cm + alta 110 cm",
                    EstadoConformidad.VERDE,
                  ),
                  OpcionParametro("solo_bajo", "Solo zona baja 80 cm", EstadoConformidad.AMARILLO),
                  OpcionParametro("solo_alto", "Solo zona alta 110 cm", EstadoConformidad.ROJO),
                ),
              nota = "UNE 170001: doble altura para atender de pie y en silla",
              articulo = "Art. 4.12.2: Recomendable doble altura 0,80 m y 1,10 m.",
            ),
          ),
      ),
    )

  fun getElementos(tipologia: Tipologia): List<ElementoDef> {
    val especificos =
      when (tipologia) {
        Tipologia.RESIDENCIAL -> elementosResidencial
        Tipologia.DEPORTIVO -> elementosDeportivo
        Tipologia.CULTURAL -> elementosCultural
      }
    return elementosComunes + especificos
  }

  val regionesCCAA: List<RegionCCAA> =
    listOf(
      RegionCCAA(
        id = "estatal",
        nombre = "Normativa estatal",
        grupo = "Estatal",
        normativa = "CTE DB-SUA + RD 505/2007 + UNE 170001:2023",
        descripcion = "Estándar estatal de aplicación general en España",
      ),
      RegionCCAA(
        id = "paisvasco",
        nombre = "País Vasco",
        grupo = "Zona Norte",
        normativa = "Decreto 68/2000 + CTE DB-SUA",
        descripcion =
          "Normativa más exigente: anchos mayores, antideslizante R12 obligatorio en exteriores",
        cambios =
          mapOf(
            "comun.rampa.ancho" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(180f, 999f),
                    amarillo = RangoRegla(150f, 179f),
                    rojo = RangoRegla(0f, 149f),
                  ),
                nota = "Decreto 68/2000 Art.14: ancho mínimo 180 cm en rampas de uso público",
                articulo =
                  "Art. 14.2: Ancho mínimo 1,80 m en rampas de acceso a edificios públicos.",
              ),
            "comun.rampa.pendiente" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(14f, 99f),
                    amarillo = RangoRegla(12f, 13f),
                    rojo = RangoRegla(1f, 11f),
                  ),
                nota =
                  "Decreto 68/2000: se recomienda 1:14 en rampas exteriores por alta pluviosidad",
                articulo = "Art. 14.3: Pendiente recomendada 8% (1:12.5) en exteriores.",
              ),
            "comun.itinerario.ancho_pasillo" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(180f, 999f),
                    amarillo = RangoRegla(150f, 179f),
                    rojo = RangoRegla(0f, 149f),
                  ),
                nota = "Decreto 68/2000 Art.10: ancho mínimo 180 cm en itinerarios públicos",
                articulo = "Art. 10.2: Ancho mínimo 1,80 m en itinerarios accesibles.",
              ),
            "comun.puerta.ancho_libre" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(100f, 999f),
                    amarillo = RangoRegla(90f, 99f),
                    rojo = RangoRegla(0f, 89f),
                  ),
                nota = "Decreto 68/2000 Art.16: ancho mínimo 100 cm puertas principales",
                articulo = "Art. 16.2: Ancho libre mínimo 1,00 m.",
              ),
            "deportivo.aparcamiento.plazas" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(4f, 999f),
                    amarillo = RangoRegla(3f, 3.9f),
                    rojo = RangoRegla(0f, 2.9f),
                  ),
                nota = "Decreto 68/2000: mínimo 4% plazas PMR",
                articulo = "Art. 30.2: Mínimo 4% del total.",
              ),
          ),
      ),
      RegionCCAA(
        id = "navarra",
        nombre = "Navarra",
        grupo = "Zona Norte",
        normativa = "Ley Foral 20/1997 + Decreto Foral 30/2002",
        descripcion = "Requisitos para zonas rurales y topografía difícil: descansos cada 5m",
        cambios =
          mapOf(
            "comun.rampa.descanso" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(0f, 5f),
                    amarillo = RangoRegla(5.1f, 9f),
                    rojo = RangoRegla(9.1f, 99f),
                  ),
                nota = "Decreto Foral 30/2002 Art.14: descansos cada 5 m en rampas",
                articulo = "Art. 14.4: Descansos cada 5 m de longitud horizontal.",
              ),
            "comun.itinerario.ancho_pasillo" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(150f, 999f),
                    amarillo = RangoRegla(120f, 149f),
                    rojo = RangoRegla(0f, 119f),
                  ),
                nota = "Decreto Foral 30/2002 Art.10: ancho mínimo 150 cm",
                articulo = "Art. 10.2: Ancho mínimo 1,50 m.",
              ),
            "cultural.espectaculos.plazas_espectaculos" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(2f, 999f),
                    amarillo = RangoRegla(1f, 1.9f),
                    rojo = RangoRegla(0f, 0.9f),
                  ),
                nota = "Decreto Foral 30/2002: mínimo 2% aforo PMR",
                articulo = "Art. 28.2: Mínimo 2% del aforo.",
              ),
          ),
      ),
      RegionCCAA(
        id = "cantabria",
        nombre = "Cantabria",
        grupo = "Zona Norte",
        normativa = "Decreto 53/2002 + CTE DB-SUA",
        descripcion =
          "Clima oceánico: antideslizante R12 obligatorio, pasamanos anti-hielo recomendados",
        cambios =
          mapOf(
            "comun.rampa.ancho" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(150f, 999f),
                    amarillo = RangoRegla(120f, 149f),
                    rojo = RangoRegla(0f, 119f),
                  ),
                nota = "Decreto 53/2002 Art.13: ancho mínimo 150 cm en rampas",
                articulo = "Art. 13.2: Ancho mínimo 1,50 m.",
              ),
            "deportivo.aparcamiento.plazas" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(4f, 999f),
                    amarillo = RangoRegla(3f, 3.9f),
                    rojo = RangoRegla(0f, 2.9f),
                  ),
                nota = "Decreto 53/2002: mínimo 4% plazas PMR",
                articulo = "Art. 25.2: Mínimo 4% del total.",
              ),
          ),
      ),
      RegionCCAA(
        id = "asturias",
        nombre = "Asturias",
        grupo = "Zona Norte",
        normativa = "Decreto 72/2006 + CTE DB-SUA",
        descripcion =
          "Topografía accidentada: admite 1:10 con descansos cada 6m en terrenos difíciles",
        cambios =
          mapOf(
            "comun.rampa.descanso" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(0f, 6f),
                    amarillo = RangoRegla(6.1f, 9f),
                    rojo = RangoRegla(9.1f, 99f),
                  ),
                nota = "Decreto 72/2006 Art.14: descansos cada 6 m en rampas exteriores",
                articulo = "Art. 14.4: Descansos cada 6 m en exteriores.",
              ),
          ),
      ),
      RegionCCAA(
        id = "galicia",
        nombre = "Galicia",
        grupo = "Zona Norte",
        normativa = "Decreto 195/2001 + CTE DB-SUA",
        descripcion =
          "Alta pluviosidad + envejecimiento: R12 obligatorio, pasamanos triple recomendados",
        cambios =
          mapOf(
            "comun.rampa.ancho" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(150f, 999f),
                    amarillo = RangoRegla(120f, 149f),
                    rojo = RangoRegla(0f, 119f),
                  ),
                nota = "Decreto 195/2001 Art.15: ancho mínimo 150 cm",
                articulo = "Art. 15.2: Ancho mínimo 1,50 m.",
              ),
          ),
      ),
      RegionCCAA(
        id = "andalucia",
        nombre = "Andalucía",
        grupo = "Otras CCAA",
        normativa = "Decreto 293/2009 + CTE DB-SUA",
        descripcion = "Anchos más exigentes: rampa 150 cm, puerta 100 cm",
        cambios =
          mapOf(
            "comun.rampa.ancho" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(150f, 999f),
                    amarillo = RangoRegla(120f, 149f),
                    rojo = RangoRegla(0f, 119f),
                  ),
                nota = "Decreto 293/2009 Art.18: ancho mínimo 150 cm en rampas",
                articulo = "Art. 18.2: Ancho mínimo 1,50 m.",
              ),
            "comun.puerta.ancho_libre" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(100f, 999f),
                    amarillo = RangoRegla(90f, 99f),
                    rojo = RangoRegla(0f, 89f),
                  ),
                nota = "Decreto 293/2009 Art.20: ancho mínimo 100 cm puertas principales",
                articulo = "Art. 20.2: Ancho libre mínimo 1,00 m.",
              ),
          ),
      ),
      RegionCCAA(
        id = "cataluna",
        nombre = "Cataluña",
        grupo = "Otras CCAA",
        normativa = "Decreto 135/1995 + CTE DB-SUA",
        descripcion = "Codi d'Accessibilitat: pendiente recomendada 1:14 en exteriores largas",
        cambios =
          mapOf(
            "comun.rampa.pendiente" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(14f, 99f),
                    amarillo = RangoRegla(12f, 13f),
                    rojo = RangoRegla(1f, 11f),
                  ),
                nota = "Codi d'Accessibilitat: se recomienda 1:14 en exteriores largas",
                articulo = "Art. 14.2: Pendiente recomendada 7% (1:14) en exteriores >6m.",
              ),
            "comun.rampa.ancho" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(150f, 999f),
                    amarillo = RangoRegla(120f, 149f),
                    rojo = RangoRegla(0f, 119f),
                  ),
                nota = "Codi d'Accessibilitat: ancho mínimo 150 cm en exteriores",
                articulo = "Art. 14.3: Ancho mínimo 1,50 m.",
              ),
          ),
      ),
      RegionCCAA(
        id = "madrid",
        nombre = "Madrid",
        grupo = "Otras CCAA",
        normativa = "Decreto 138/2004 + CTE DB-SUA",
        descripcion = "Descansos cada 8m, ancho itinerario 150 cm, 2% plazas PMR espectáculos",
        cambios =
          mapOf(
            "comun.rampa.descanso" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(0f, 8f),
                    amarillo = RangoRegla(8.1f, 10f),
                    rojo = RangoRegla(10.1f, 99f),
                  ),
                nota = "Decreto 138/2004 Art.12: descansos cada 8 m",
                articulo = "Art. 12.3: Descansos cada 8 m.",
              ),
            "comun.itinerario.ancho_pasillo" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(150f, 999f),
                    amarillo = RangoRegla(120f, 149f),
                    rojo = RangoRegla(0f, 119f),
                  ),
                nota = "Decreto 138/2004 Art.10: ancho mínimo 150 cm",
                articulo = "Art. 10.2: Ancho mínimo 1,50 m.",
              ),
            "cultural.espectaculos.plazas_espectaculos" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(2f, 999f),
                    amarillo = RangoRegla(1f, 1.9f),
                    rojo = RangoRegla(0f, 0.9f),
                  ),
                nota = "Decreto 138/2004: mínimo 2% aforo PMR",
                articulo = "Art. 28.2: Mínimo 2% del aforo.",
              ),
          ),
      ),
      RegionCCAA(
        id = "valencia",
        nombre = "Valencia",
        grupo = "Otras CCAA",
        normativa = "Decreto 39/2004 + CTE DB-SUA",
        descripcion = "Fuerza apertura 20 N, encimera 80 cm, puerta 100 cm",
        cambios =
          mapOf(
            "comun.puerta.fuerza" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(0f, 20f),
                    amarillo = RangoRegla(21f, 30f),
                    rojo = RangoRegla(31f, 999f),
                  ),
                nota = "Decreto 39/2004 Art.15: fuerza máxima 20 N",
                articulo = "Art. 15.3: Fuerza máxima 20 N (2 kg).",
              ),
            "residencial.cocina.encimera" to
              ModificacionParametro(
                reglas =
                  ReglasParametro(
                    verde = RangoRegla(0f, 80f),
                    amarillo = RangoRegla(81f, 85f),
                    rojo = RangoRegla(86f, 999f),
                  ),
                nota = "Decreto 39/2004: encimera máxima 80 cm",
                articulo = "Art. 22.2: Altura máxima 0,80 m.",
              ),
          ),
      ),
    )

  fun getRegion(id: String): RegionCCAA =
    regionesCCAA.find { it.id == id } ?: regionesCCAA.first()

  fun getCadenaBase(tipologia: Tipologia): List<EslabonCadena> =
    when (tipologia) {
      Tipologia.RESIDENCIAL ->
        listOf(
          EslabonCadena("acera", "Acera", critico = true),
          EslabonCadena("entrada", "Entrada", critico = true),
          EslabonCadena("ascensor", "Ascensor", critico = true),
          EslabonCadena("pasillo", "Pasillo", critico = true),
          EslabonCadena("vivienda", "Vivienda", critico = false),
        )
      Tipologia.DEPORTIVO ->
        listOf(
          EslabonCadena("transporte", "Transporte", critico = true),
          EslabonCadena("parking", "Parking", critico = true),
          EslabonCadena("acceso", "Acceso", critico = true),
          EslabonCadena("taquilla", "Taquilla", critico = false),
          EslabonCadena("graderia", "Gradería", critico = false),
          EslabonCadena("vestuario", "Vestuario", critico = false),
        )
      Tipologia.CULTURAL ->
        listOf(
          EslabonCadena("entorno", "Entorno", critico = true),
          EslabonCadena("acceso", "Acceso", critico = true),
          EslabonCadena("itinerario", "Itinerario", critico = true),
          EslabonCadena("senalizacion", "Señalización", critico = false),
          EslabonCadena("servicios", "Servicios", critico = false),
        )
    }
}
