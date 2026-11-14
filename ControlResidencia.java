import java.util.Scanner;
import java.time.LocalDate;
import java.time.DateTimeException;

/**
 * Aplicacion educativa de consola para administrar una residencia estudiantil.
 * Los datos se mantienen en arreglos durante la ejecucion y no se guardan al salir.
 */
public class ControlResidencia {
    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            // Solicita los datos generales y los limites que determinan el tamano
            // de los arreglos usados para almacenar apartamentos y estudiantes.
            String[] configuracion = new String[5];
            String[] etiquetasConfiguracion = {
                "Nombre de la residencia", "Jefe del Consejo de Residencia",
                "Profesor responsable", "Maximo de apartamentos (1..10000)",
                "Maximo de estudiantes (1..100000)"
            };
            System.out.println("CONTROL DE RESIDENCIA - Datos en memoria");
            for (int f = 0; f < configuracion.length; f++) {
                while (true) {
                    System.out.println(etiquetasConfiguracion[f] + ":");
                    if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                    String valor = entrada.nextLine().trim();
                    if (valor.isEmpty()) { System.out.println("ERROR: campo obligatorio."); continue; }
                    if (f >= 3) {
                        try {
                            int numero = Integer.parseInt(valor);
                            int limite = f == 3 ? 10000 : 100000;
                            if (numero < 1 || numero > limite) {
                                System.out.println("ERROR: limite fuera de rango."); continue;
                            }
                            valor = Integer.toString(numero);
                        } catch (NumberFormatException ex) {
                            System.out.println("ERROR: escriba un entero."); continue;
                        }
                    }
                    configuracion[f] = valor;
                    break;
                }
            }
            int maxApartamentos = Integer.parseInt(configuracion[3]);
            int maxEstudiantes = Integer.parseInt(configuracion[4]);

            // Estructuras de almacenamiento:
            // Apartamento: numero, capacidad, jefe y profesor.
            String[][] apartamentos = new String[maxApartamentos][];
            // Estudiante: nombre, identidad, tipo, nacimiento (anio completo),
            // anio academico, carrera, apartamento, direccion, pais, pasaporte,
            // embajada, anio de entrada y notas de evaluacion.
            String[][] estudiantes = new String[maxEstudiantes][];
            String[] etiquetasEstudiante = {
                "Nombre del estudiante", "Identidad (11 digitos, AAMMDDxxxxx)",
                "Tipo (1 cubano, 2 extranjero)", "Anio completo de nacimiento (ej. 1996)",
                "Anio academico (entero positivo)", "Carrera", "Numero del apartamento",
                "Direccion particular", "Pais de procedencia (distinto de Cuba)",
                "Pasaporte", "Direccion de la embajada", "Anio de entrada al pais",
                "Nota del jefe de residencia (2..5)", "Nota del jefe de apartamento (2..5)",
                "Nota del profesor del apartamento (2..5)", "Nota de relaciones internacionales (2..5)"
            };
            String[] categorias = {"Sin evaluar", "Mal", "Regular", "Bien", "Excelente"};
            int[] evaluacionEstudiante = new int[maxEstudiantes];
            int[] evaluacionApartamento = new int[maxApartamentos];
            int[] ocupacion = new int[maxApartamentos];
            int[] malosApartamento = new int[maxApartamentos];
            int[] regularesApartamento = new int[maxApartamentos];
            int[] excelentesApartamento = new int[maxApartamentos];

            // El menu se repite hasta elegir salir o terminar la entrada. Al inicio
            // de cada ciclo se recalculan ocupaciones, cantidades y evaluaciones
            // para que los reportes reflejen el estado actual de los registros.
            while (true) {
                int totalEstudiantes = 0, cubanos = 0, extranjeros = 0, totalApartamentos = 0;
                for (int a = 0; a < maxApartamentos; a++) {
                    ocupacion[a] = 0; malosApartamento[a] = 0;
                    regularesApartamento[a] = 0; excelentesApartamento[a] = 0;
                    evaluacionApartamento[a] = 0;
                    if (apartamentos[a] != null) totalApartamentos++;
                }
                for (int e = 0; e < maxEstudiantes; e++) {
                    evaluacionEstudiante[e] = 0;
                    if (estudiantes[e] == null) continue;
                    totalEstudiantes++;
                    boolean extranjero = estudiantes[e][2].equals("2");
                    if (extranjero) extranjeros++; else cubanos++;
                    int suma = 0;
                    boolean hayDos = false;
                    // Los cubanos tienen tres notas y los extranjeros cuatro.
                    int cantidadNotas = extranjero ? 4 : 3;
                    for (int n = 12; n < 12 + cantidadNotas; n++) {
                        int nota = Integer.parseInt(estudiantes[e][n]);
                        suma += nota;
                        if (nota == 2) hayDos = true;
                    }
                    // Clasifica al estudiante: Mal si tiene alguna nota 2;
                    // Regular si el promedio es menor que 4; Bien hasta 4.75;
                    // Excelente por encima de ese umbral. Se evitan decimales.
                    int categoria = hayDos ? 1 : suma < 4 * cantidadNotas ? 2
                        : suma * 4 <= 19 * cantidadNotas ? 3 : 4;
                    evaluacionEstudiante[e] = categoria;
                    for (int a = 0; a < maxApartamentos; a++) {
                        if (apartamentos[a] != null && apartamentos[a][0].equals(estudiantes[e][6])) {
                            ocupacion[a]++;
                            if (categoria == 1) malosApartamento[a]++;
                            if (categoria == 2) regularesApartamento[a]++;
                            if (categoria == 4) excelentesApartamento[a]++;
                            break;
                        }
                    }
                }

                // Evalua solo apartamentos ocupados: Mal si tienen un estudiante
                // Mal, Excelente si todos son Excelentes, Regular si al menos el
                // 30 % es Regular y Bien en los demas casos.
                int evaluables = 0, apartamentosMal = 0, apartamentosRegular = 0, apartamentosExcelente = 0;
                for (int a = 0; a < maxApartamentos; a++) {
                    if (apartamentos[a] == null || ocupacion[a] == 0) continue;
                    int categoria = malosApartamento[a] > 0 ? 1
                        : excelentesApartamento[a] == ocupacion[a] ? 4
                        : regularesApartamento[a] * 100L >= ocupacion[a] * 30L ? 2 : 3;
                    evaluacionApartamento[a] = categoria;
                    evaluables++;
                    if (categoria == 1) apartamentosMal++;
                    if (categoria == 2) apartamentosRegular++;
                    if (categoria == 4) apartamentosExcelente++;
                }

                // La residencia queda Sin evaluar si no hay apartamentos ocupados.
                // En caso contrario: Mal si al menos el 5 % es Mal; Excelente si
                // todos son Excelentes; Regular si al menos el 30 % es Regular;
                // Bien en los demas casos.
                int evaluacionResidencia = evaluables == 0 ? 0
                    : apartamentosMal * 100L >= evaluables * 5L ? 1
                    : apartamentosExcelente == evaluables ? 4
                    : apartamentosRegular * 100L >= evaluables * 30L ? 2 : 3;

                System.out.println("\nMENU - " + configuracion[0]);
                System.out.println("1. Adicionar apartamento\n2. Adicionar estudiante\n3. Eliminar estudiante");
                System.out.println("4. Modificar estudiante (reemplazo completo; permite traslado)");
                System.out.println("5. Extranjeros por pais o todos\n6. Estudiantes Mal y sus direcciones");
                System.out.println("7. Listar apartamentos por categoria\n8. Contar apartamentos por categoria");
                System.out.println("9. Apartamentos con mas de dos estudiantes Mal\n10. Cumpleanios por mes");
                System.out.println("11. Cantidad de cubanos y extranjeros\n12. Evaluacion de la residencia");
                System.out.println("13. Todos los estudiantes\n14. Todos los apartamentos\n15. Datos de la residencia\n0. Salir");
                System.out.println("Opcion:");
                if (!entrada.hasNextLine()) { System.out.println("Fin de entrada. Datos no guardados."); break; }
                int opcion;
                try { opcion = Integer.parseInt(entrada.nextLine().trim()); }
                catch (NumberFormatException ex) { System.out.println("ERROR: opcion no valida."); continue; }
                if (opcion == 0) { System.out.println("Fin. Los datos en memoria se han descartado."); break; }
                if (opcion < 0 || opcion > 15) { System.out.println("ERROR: opcion no valida."); continue; }

                // Registra un apartamento en la primera posicion libre. Valida
                // que el numero no se repita y permite cancelar sin guardar.
                if (opcion == 1) {
                    int libre = -1;
                    for (int a = 0; a < maxApartamentos; a++) if (apartamentos[a] == null) { libre = a; break; }
                    if (libre == -1) { System.out.println("ERROR: limite de apartamentos alcanzado."); continue; }
                    String[] nuevo = new String[4];
                    String[] etiquetas = {"Numero del apartamento", "Capacidad maxima", "Jefe del apartamento", "Profesor del apartamento"};
                    boolean cancelado = false;
                    for (int f = 0; f < 4; f++) {
                        while (true) {
                            System.out.println(etiquetas[f] + " (:cancelar para volver):");
                            if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                            String valor = entrada.nextLine().trim();
                            if (valor.equalsIgnoreCase(":cancelar")) { cancelado = true; break; }
                            if (valor.isEmpty()) { System.out.println("ERROR: campo obligatorio."); continue; }
                            if (f <= 1) {
                                int numero;
                                try { numero = Integer.parseInt(valor); }
                                catch (NumberFormatException ex) { System.out.println("ERROR: escriba un entero positivo."); continue; }
                                if (numero <= 0) { System.out.println("ERROR: escriba un entero positivo."); continue; }
                                valor = Integer.toString(numero);
                                boolean duplicado = false;
                                if (f == 0) for (int a = 0; a < maxApartamentos; a++)
                                    if (apartamentos[a] != null && apartamentos[a][0].equals(valor)) duplicado = true;
                                if (duplicado) { System.out.println("ERROR: apartamento duplicado."); continue; }
                            }
                            nuevo[f] = valor; break;
                        }
                        if (cancelado) break;
                    }
                    if (cancelado) System.out.println("Operacion cancelada; sin cambios.");
                    else { apartamentos[libre] = nuevo; System.out.println("OK: apartamento registrado."); }

                // Las opciones 2, 3 y 4 registran, eliminan o reemplazan un
                // estudiante. El alta y la modificacion validan todos sus datos;
                // al modificar se admite cambiarlo de apartamento.
                } else if (opcion == 2 || opcion == 3 || opcion == 4) {
                    int indice = -1;
                    if (opcion == 2) {
                        if (totalApartamentos == 0) { System.out.println("ERROR: primero registre un apartamento."); continue; }
                        boolean hayPlaza = false;
                        for (int a = 0; a < maxApartamentos; a++)
                            if (apartamentos[a] != null && ocupacion[a] < Integer.parseInt(apartamentos[a][1])) hayPlaza = true;
                        if (!hayPlaza) { System.out.println("ERROR: no hay apartamentos con capacidad disponible."); continue; }
                        for (int e = 0; e < maxEstudiantes; e++) if (estudiantes[e] == null) { indice = e; break; }
                        if (indice == -1) { System.out.println("ERROR: limite de estudiantes alcanzado."); continue; }
                    } else {
                        System.out.println("Identidad del estudiante (:cancelar para volver):");
                        if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                        String identidad = entrada.nextLine().trim();
                        if (identidad.equalsIgnoreCase(":cancelar")) { System.out.println("Operacion cancelada; sin cambios."); continue; }
                        for (int e = 0; e < maxEstudiantes; e++)
                            if (estudiantes[e] != null && estudiantes[e][1].equals(identidad)) { indice = e; break; }
                        if (indice == -1) { System.out.println("ERROR: estudiante inexistente."); continue; }
                    }
                    if (opcion == 3) {
                        System.out.println("Eliminar a " + estudiantes[indice][0] + "? Escriba SI para confirmar:");
                        if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                        if (entrada.nextLine().trim().equalsIgnoreCase("SI")) {
                            estudiantes[indice] = null;
                            System.out.println("OK: estudiante eliminado.");
                        } else System.out.println("Operacion cancelada; sin cambios.");
                        continue;
                    }
                    String[] nuevo = new String[16];
                    boolean cancelado = false;
                    System.out.println("Introduzca todos los datos. :cancelar descarta la operacion completa.");
                    for (int f = 0; f < nuevo.length; f++) {
                        if (f >= 7 && nuevo[2].equals("1") && (f == 8 || f == 9 || f == 10 || f == 11 || f == 15)) {
                            nuevo[f] = f == 8 ? "Cuba" : (f == 11 || f == 15 ? "0" : ""); continue;
                        }
                        if (f == 7 && nuevo[2].equals("2")) { nuevo[f] = ""; continue; }
                        while (true) {
                            System.out.println(etiquetasEstudiante[f] + ":");
                            if (!entrada.hasNextLine()) { System.out.println("Fin de entrada. Operacion no aplicada."); return; }
                            String valor = entrada.nextLine().trim();
                            if (valor.equalsIgnoreCase(":cancelar")) { cancelado = true; break; }
                            if (valor.isEmpty()) { System.out.println("ERROR: campo obligatorio."); continue; }
                            String error = "";
                            if (f == 1) {
                                if (!valor.matches("[0-9]{11}")) error = "identidad debe contener 11 digitos.";
                                else {
                                    int mes = Integer.parseInt(valor.substring(2, 4));
                                    int dia = Integer.parseInt(valor.substring(4, 6));
                                    try { LocalDate.of(2000, mes, dia); }
                                    catch (DateTimeException ex) { error = "mes o dia de identidad invalido."; }
                                    for (int e = 0; e < maxEstudiantes; e++)
                                        if (e != indice && estudiantes[e] != null && estudiantes[e][1].equals(valor))
                                            error = "identidad duplicada.";
                                }
                            } else if (f == 8) {
                                if (valor.equalsIgnoreCase("Cuba") || valor.equalsIgnoreCase("cubano") || valor.equalsIgnoreCase("cubana"))
                                    error = "un extranjero debe tener un pais distinto de Cuba.";
                            } else if (f == 9) {
                                for (int e = 0; e < maxEstudiantes; e++)
                                    if (e != indice && estudiantes[e] != null && estudiantes[e][2].equals("2")
                                            && estudiantes[e][9].equalsIgnoreCase(valor)) error = "pasaporte duplicado.";
                            } else if (f == 2 || f == 3 || f == 4 || f == 6 || f == 11 || f >= 12) {
                                try {
                                    int numero = Integer.parseInt(valor);
                                    valor = Integer.toString(numero);
                                    if (f == 2 && numero != 1 && numero != 2) error = "tipo debe ser 1 o 2.";
                                    if (f == 3) {
                                        int anioActual = LocalDate.now().getYear();
                                        if (numero < 1900 || numero > anioActual) error = "anio de nacimiento fuera de rango (1900..actual).";
                                        else if (numero % 100 != Integer.parseInt(nuevo[1].substring(0, 2)))
                                            error = "anio completo no coincide con la identidad.";
                                        else {
                                            try {
                                                LocalDate nacimiento = LocalDate.of(numero,
                                                    Integer.parseInt(nuevo[1].substring(2, 4)), Integer.parseInt(nuevo[1].substring(4, 6)));
                                                if (nacimiento.isAfter(LocalDate.now())) error = "fecha de nacimiento futura.";
                                            } catch (DateTimeException ex) { error = "fecha de nacimiento inexistente para ese anio."; }
                                        }
                                    }
                                    if (f == 4 && numero < 1) error = "anio academico debe ser positivo.";
                                    if (f == 6) {
                                        int destino = -1;
                                        for (int a = 0; a < maxApartamentos; a++)
                                            if (apartamentos[a] != null && apartamentos[a][0].equals(valor)) { destino = a; break; }
                                        if (destino == -1) error = "apartamento inexistente.";
                                        else {
                                            int residentes = ocupacion[destino];
                                            if (estudiantes[indice] != null && estudiantes[indice][6].equals(valor)) residentes--;
                                            if (residentes >= Integer.parseInt(apartamentos[destino][1])) error = "apartamento sin capacidad disponible.";
                                        }
                                    }
                                    if (f == 11 && (numero < Integer.parseInt(nuevo[3]) || numero > LocalDate.now().getYear()))
                                        error = "anio de entrada debe estar entre nacimiento y anio actual.";
                                    if (f >= 12 && (numero < 2 || numero > 5)) error = "nota debe ser un entero entre 2 y 5.";
                                } catch (NumberFormatException ex) { error = "escriba un entero valido."; }
                            }
                            if (!error.isEmpty()) { System.out.println("ERROR: " + error); continue; }
                            nuevo[f] = valor; break;
                        }
                        if (cancelado) break;
                    }
                    if (cancelado) System.out.println("Operacion cancelada; sin cambios.");
                    else {
                        estudiantes[indice] = nuevo;
                        System.out.println(opcion == 2 ? "OK: estudiante registrado." : "OK: estudiante modificado.");
                    }

                // Consultas sobre estudiantes: extranjeros por pais (5),
                // estudiantes Mal y su direccion correspondiente (6),
                // cumpleanios por mes (10) y listado detallado (13).
                } else if (opcion == 5 || opcion == 6 || opcion == 10 || opcion == 13) {
                    String filtroPais = "*";
                    int mes = 0;
                    if (opcion == 5) {
                        while (true) {
                            System.out.println("Pais a consultar (* para todos, :cancelar para volver):");
                            if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                            filtroPais = entrada.nextLine().trim();
                            if (!filtroPais.isEmpty()) break;
                            System.out.println("ERROR: indique un pais o *.");
                        }
                        if (filtroPais.equalsIgnoreCase(":cancelar")) continue;
                    }
                    if (opcion == 10) {
                        boolean cancelado = false;
                        while (true) {
                            System.out.println("Mes de cumpleanios (1..12, :cancelar para volver):");
                            if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                            String valor = entrada.nextLine().trim();
                            if (valor.equalsIgnoreCase(":cancelar")) { cancelado = true; break; }
                            try { mes = Integer.parseInt(valor); }
                            catch (NumberFormatException ex) { mes = 0; }
                            if (mes >= 1 && mes <= 12) break;
                            System.out.println("ERROR: mes debe estar entre 1 y 12.");
                        }
                        if (cancelado) continue;
                    }
                    int encontrados = 0;
                    for (int e = 0; e < maxEstudiantes; e++) {
                        if (estudiantes[e] == null) continue;
                        String[] s = estudiantes[e];
                        if (opcion == 5 && (!s[2].equals("2") || (!filtroPais.equals("*") && !s[8].equalsIgnoreCase(filtroPais)))) continue;
                        if (opcion == 6 && evaluacionEstudiante[e] != 1) continue;
                        if (opcion == 10 && Integer.parseInt(s[1].substring(2, 4)) != mes) continue;
                        encontrados++;
                        System.out.println("Estudiante | " + s[0] + " | ID: " + s[1] + " | Apto: " + s[6]
                            + " | Pais: " + s[8] + " | Evaluacion: " + categorias[evaluacionEstudiante[e]]);
                        if (opcion == 6) System.out.println(s[2].equals("1")
                            ? "Direccion particular: " + s[7] : "Direccion de la embajada: " + s[10]);
                        if (opcion == 10 || opcion == 13) System.out.println("Nacimiento: " + s[1].substring(4, 6)
                            + "/" + s[1].substring(2, 4) + "/" + s[3]);
                        if (opcion == 13) {
                            System.out.println("Carrera: " + s[5] + " | Anio academico: " + s[4]);
                            if (s[2].equals("1")) System.out.println("Direccion particular: " + s[7]);
                            else System.out.println("Pasaporte: " + s[9] + " | Embajada: " + s[10] + " | Entrada: " + s[11]);
                            System.out.println("Notas: residencia=" + s[12] + ", apartamento=" + s[13] + ", profesor=" + s[14]
                                + (s[2].equals("2") ? ", relaciones internacionales=" + s[15] : ""));
                        }
                    }
                    System.out.println("Estudiantes encontrados: " + encontrados);

                // Consultas sobre apartamentos: listado por categoria (7),
                // conteo por categoria (8), apartamentos con mas de dos estudiantes
                // Mal (9) y listado general con responsables (14).
                } else if (opcion == 7 || opcion == 8 || opcion == 9 || opcion == 14) {
                    int filtro = -1;
                    if (opcion == 7 || opcion == 8) {
                        boolean cancelado = false;
                        while (true) {
                            System.out.println("Categoria: 1 Mal, 2 Regular, 3 Bien, 4 Excelente (:cancelar para volver):");
                            if (!entrada.hasNextLine()) { System.out.println("Fin de entrada."); return; }
                            String valor = entrada.nextLine().trim();
                            if (valor.equalsIgnoreCase(":cancelar")) { cancelado = true; break; }
                            try { filtro = Integer.parseInt(valor); }
                            catch (NumberFormatException ex) { filtro = -1; }
                            if (filtro >= 1 && filtro <= 4) break;
                            System.out.println("ERROR: categoria debe estar entre 1 y 4.");
                        }
                        if (cancelado) continue;
                    }
                    int encontrados = 0;
                    for (int a = 0; a < maxApartamentos; a++) {
                        if (apartamentos[a] == null) continue;
                        if ((opcion == 7 || opcion == 8) && evaluacionApartamento[a] != filtro) continue;
                        if (opcion == 9 && malosApartamento[a] <= 2) continue;
                        encontrados++;
                        if (opcion != 8) System.out.println("Apartamento | " + apartamentos[a][0]
                            + " | Ocupacion: " + ocupacion[a] + "/" + apartamentos[a][1]
                            + " | Evaluacion: " + categorias[evaluacionApartamento[a]]
                            + " | Estudiantes Mal: " + malosApartamento[a]
                            + (opcion == 14 ? " | Jefe: " + apartamentos[a][2] + " | Profesor: " + apartamentos[a][3] : ""));
                    }
                    System.out.println("Apartamentos encontrados: " + encontrados);

                // Reportes resumidos: cantidad por nacionalidad (11), evaluacion
                // general y apartamentos evaluables (12), o datos de configuracion
                // y uso de capacidad (15).
                } else if (opcion == 11) {
                    System.out.println("Cubanos: " + cubanos + " | Extranjeros: " + extranjeros + " | Total: " + totalEstudiantes);
                } else if (opcion == 12) {
                    System.out.println("Evaluacion de la residencia: " + categorias[evaluacionResidencia]);
                    System.out.println("Apartamentos evaluables: " + evaluables + " | Sin evaluar: " + (totalApartamentos - evaluables));
                } else if (opcion == 15) {
                    System.out.println("Residencia: " + configuracion[0] + " | Jefe: " + configuracion[1] + " | Profesor: " + configuracion[2]);
                    System.out.println("Apartamentos: " + totalApartamentos + "/" + maxApartamentos + " | Estudiantes: " + totalEstudiantes + "/" + maxEstudiantes);
                }
            }
        } catch (NumberFormatException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }
}
