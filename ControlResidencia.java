import java.util.Scanner;
import java.time.LocalDate;
import java.time.DateTimeException;

/**
 * Aplicacion educativa de consola para administrar una residencia estudiantil.
 * Los datos se mantienen en arreglos durante la ejecucion y no se guardan al
 * salir.
 */
public class ControlResidencia {
    public static void main(String[] args) {
        // El try-with-resources cierra el Scanner automaticamente cuando el
        // programa termina, incluso si se sale antes por fin de entrada.
        try (Scanner entrada = new Scanner(System.in)) {
            // Solicita los datos generales y los limites que determinan el tamano
            // de los arreglos usados para almacenar apartamentos y estudiantes.
            // Posiciones: nombre de la residencia, jefe, profesor, maximo de
            // apartamentos y maximo de estudiantes, en ese orden.
            String[] configuracion = new String[5];
            String[] etiquetasConfiguracion = {
                    "Nombre de la residencia",
                    "Jefe del Consejo de Residencia",
                    "Profesor responsable",
                    "Maximo de apartamentos (1..10000)",
                    "Maximo de estudiantes (1..100000)"
            };
            System.out.println("CONTROL DE RESIDENCIA - Datos en memoria");
            // f representa la posicion del dato que se esta solicitando.
            for (int f = 0; f < configuracion.length; f++) {
                // Cada dato se vuelve a solicitar mientras este vacio o no cumpla
                // las reglas de validacion correspondientes a su posicion.
                while (true) {
                    System.out.println(etiquetasConfiguracion[f] + ":");
                    // Si ya no hay otra linea para leer, no se puede continuar
                    // solicitando la configuracion y se termina main.
                    if (!entrada.hasNextLine()) {
                        System.out.println("Fin de entrada.");
                        return;
                    }
                    String valor = entrada.nextLine().trim();
                    // trim elimina espacios al principio y al final; un valor
                    // vacio se rechaza y el ciclo vuelve a solicitarlo.
                    if (valor.isEmpty()) {
                        System.out.println("ERROR: campo obligatorio.");
                        continue;
                    }
                    // Los dos ultimos datos son limites numericos para los arreglos.
                    if (f >= 3) {
                        try {
                            int numero = Integer.parseInt(valor);
                            // El indice 3 corresponde al maximo de apartamentos;
                            // el indice 4, al maximo de estudiantes.
                            int limite = f == 3 ? 10000 : 100000;
                            if (numero < 1 || numero > limite) {
                                System.out.println("ERROR: limite fuera de rango.");
                                continue;
                            }
                            valor = Integer.toString(numero);
                        } catch (NumberFormatException ex) {
                            System.out.println("ERROR: escriba un entero.");
                            continue;
                        }
                    }
                    // Guarda el valor validado en la misma posicion que su etiqueta.
                    configuracion[f] = valor;
                    break;
                }
            }
            // Convierte los limites guardados como texto a enteros para dimensionar
            // los arreglos de registros.
            int maxApartamentos = Integer.parseInt(configuracion[3]);
            int maxEstudiantes = Integer.parseInt(configuracion[4]);

            // Estructuras de almacenamiento:
            // Cada apartamento se guarda en una fila con esta estructura:
            // [0] numero, [1] capacidad, [2] jefe y [3] profesor.
            String[][] apartamentos = new String[maxApartamentos][];
            // Cada estudiante ocupa una fila de 16 campos:
            // [0] nombre, [1] identidad, [2] tipo, [3] nacimiento (anio),
            // [4] anio academico, [5] carrera, [6] apartamento, [7] direccion,
            // [8] pais, [9] pasaporte, [10] embajada, [11] entrada al pais,
            // [12..15] notas de evaluacion.
            String[][] estudiantes = new String[maxEstudiantes][];
            String[] etiquetasEstudiante = {
                    "Nombre del estudiante",
                    "Identidad (11 digitos, AAMMDDxxxxx)",
                    "Tipo (1 cubano, 2 extranjero)",
                    "Anio completo de nacimiento (ej. 1996)",
                    "Anio academico (entero positivo)",
                    "Carrera",
                    "Numero del apartamento",
                    "Direccion particular",
                    "Pais de procedencia (distinto de Cuba)",
                    "Pasaporte",
                    "Direccion de la embajada",
                    "Anio de entrada al pais",
                    "Nota del jefe de residencia (2..5)",
                    "Nota del jefe de apartamento (2..5)",
                    "Nota del profesor del apartamento (2..5)",
                    "Nota de relaciones internacionales (2..5)"
            };
            // El numero de cada categoria se usa como indice en este arreglo:
            // 0 sin evaluar, 1 Mal, 2 Regular, 3 Bien y 4 Excelente.
            String[] categorias = { "Sin evaluar", "Mal", "Regular", "Bien", "Excelente" };
            // Estos arreglos guardan resultados recalculados en cada vuelta del
            // menu: categoria individual, categoria del apartamento, ocupacion y
            // cantidades de estudiantes por categoria dentro de cada apartamento.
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
                // Reinicia los totales porque se calculan de nuevo con los datos
                // actuales al comienzo de cada iteracion del menu.
                int totalEstudiantes = 0, cubanos = 0, extranjeros = 0, totalApartamentos = 0;
                for (int a = 0; a < maxApartamentos; a++) {
                    ocupacion[a] = 0;
                    malosApartamento[a] = 0;
                    regularesApartamento[a] = 0;
                    excelentesApartamento[a] = 0;
                    evaluacionApartamento[a] = 0;
                    // Una fila null indica una posicion libre; solo las filas con
                    // datos cuentan como apartamentos registrados.
                    if (apartamentos[a] != null)
                        totalApartamentos++;
                }
                for (int e = 0; e < maxEstudiantes; e++) {
                    evaluacionEstudiante[e] = 0;
                    // Las posiciones libres no participan en los totales ni en
                    // los calculos de evaluacion.
                    if (estudiantes[e] == null)
                        continue;
                    totalEstudiantes++;
                    // El campo [2] contiene "1" para cubano y "2" para extranjero.
                    boolean extranjero = estudiantes[e][2].equals("2");
                    if (extranjero)
                        extranjeros++;
                    else
                        cubanos++;
                    int suma = 0;
                    boolean hayDos = false;
                    // Los cubanos tienen tres notas y los extranjeros cuatro.
                    int cantidadNotas = extranjero ? 4 : 3;
                    for (int n = 12; n < 12 + cantidadNotas; n++) {
                        int nota = Integer.parseInt(estudiantes[e][n]);
                        suma += nota;
                        // Una sola nota minima basta para que la categoria final
                        // del estudiante sea Mal.
                        if (nota == 2)
                            hayDos = true;
                    }
                    // Clasifica al estudiante: Mal si tiene alguna nota 2;
                    // Regular si el promedio es menor que 4; Bien hasta 4.75;
                    // Excelente por encima de ese umbral. Se evitan decimales.
                    // La expresion compara sumas enteras con el promedio requerido.
                    int categoria = hayDos ? 1
                            : suma < 4 * cantidadNotas ? 2
                                    : suma * 4 <= 19 * cantidadNotas ? 3 : 4;
                    evaluacionEstudiante[e] = categoria;
                    // Busca el apartamento cuyo numero coincide con el campo [6]
                    // del estudiante, y actualiza sus totales de ocupacion y notas.
                    for (int a = 0; a < maxApartamentos; a++) {
                        if (apartamentos[a] != null && apartamentos[a][0].equals(estudiantes[e][6])) {
                            ocupacion[a]++;
                            // Los contadores por categoria se usan luego para evaluar
                            // el apartamento que contiene a este estudiante.
                            if (categoria == 1)
                                malosApartamento[a]++;
                            if (categoria == 2)
                                regularesApartamento[a]++;
                            if (categoria == 4)
                                excelentesApartamento[a]++;
                            break;
                        }
                    }
                }

                // Evalua solo apartamentos ocupados: Mal si tienen un estudiante
                // Mal, Excelente si todos son Excelentes, Regular si al menos el
                // 30 % es Regular y Bien en los demas casos.
                int evaluables = 0, apartamentosMal = 0, apartamentosRegular = 0, apartamentosExcelente = 0;
                for (int a = 0; a < maxApartamentos; a++) {
                    // Los apartamentos vacios o no registrados no reciben
                    // evaluacion y no forman parte del total evaluable.
                    if (apartamentos[a] == null || ocupacion[a] == 0)
                        continue;
                    // La prioridad es: algun Mal, todos Excelentes, al menos 30 %
                    // Regular; si ninguna regla aplica, el resultado es Bien.
                    int categoria = malosApartamento[a] > 0 ? 1
                            : excelentesApartamento[a] == ocupacion[a] ? 4
                                    : regularesApartamento[a] * 100L >= ocupacion[a] * 30L ? 2 : 3;
                    evaluacionApartamento[a] = categoria;
                    evaluables++;
                    // Cuenta apartamentos por categoria para calcular la nota
                    // global de la residencia mas adelante.
                    if (categoria == 1)
                        apartamentosMal++;
                    if (categoria == 2)
                        apartamentosRegular++;
                    if (categoria == 4)
                        apartamentosExcelente++;
                }

                // La residencia queda Sin evaluar si no hay apartamentos ocupados.
                // En caso contrario: Mal si al menos el 5 % es Mal; Excelente si
                // todos son Excelentes; Regular si al menos el 30 % es Regular;
                // Bien en los demas casos.
                int evaluacionResidencia = evaluables == 0 ? 0
                        : apartamentosMal * 100L >= evaluables * 5L ? 1
                                : apartamentosExcelente == evaluables ? 4
                                        : apartamentosRegular * 100L >= evaluables * 30L ? 2 : 3;

                // Presenta el menu y espera una opcion. La configuracion [0] es
                // el nombre de la residencia introducido al iniciar el programa.
                System.out.println("\nMENU - " + configuracion[0]);
                System.out.println("1. Adicionar apartamento\n2. Adicionar estudiante\n3. Eliminar estudiante");
                System.out.println("4. Modificar estudiante (reemplazo completo; permite traslado)");
                System.out.println("5. Extranjeros por pais o todos\n6. Estudiantes Mal y sus direcciones");
                System.out.println("7. Listar apartamentos por categoria\n8. Contar apartamentos por categoria");
                System.out.println("9. Apartamentos con mas de dos estudiantes Mal\n10. Cumpleanios por mes");
                System.out.println("11. Cantidad de cubanos y extranjeros\n12. Evaluacion de la residencia");
                System.out.println(
                        "13. Todos los estudiantes\n14. Todos los apartamentos\n15. Datos de la residencia\n0. Salir");
                System.out.println("Opcion:");
                // Fin de entrada equivale a salir, pues ya no es posible recibir
                // una opcion del usuario.
                if (!entrada.hasNextLine()) {
                    System.out.println("Fin de entrada. Datos no guardados.");
                    break;
                }
                int opcion;
                try {
                    opcion = Integer.parseInt(entrada.nextLine().trim());
                } catch (NumberFormatException ex) {
                    // Si la linea no representa un entero, vuelve al menu sin
                    // ejecutar ninguna operacion.
                    System.out.println("ERROR: opcion no valida.");
                    continue;
                }
                // La opcion 0 termina el ciclo; cualquier otro numero debe
                // corresponder a una de las opciones impresas en el menu.
                if (opcion == 0) {
                    System.out.println("Fin. Los datos en memoria se han descartado.");
                    break;
                }
                if (opcion < 0 || opcion > 15) {
                    System.out.println("ERROR: opcion no valida.");
                    continue;
                }

                // Registra un apartamento en la primera posicion libre. Valida
                // que el numero no se repita y permite cancelar sin guardar.
                if (opcion == 1) {
                    int libre = -1;
                    // Busca la primera fila vacia para reutilizar espacios que
                    // hayan quedado libres al eliminar registros.
                    for (int a = 0; a < maxApartamentos; a++)
                        if (apartamentos[a] == null) {
                            libre = a;
                            break;
                        }
                    // Si libre sigue en -1, todas las posiciones estan ocupadas.
                    if (libre == -1) {
                        System.out.println("ERROR: limite de apartamentos alcanzado.");
                        continue;
                    }
                    String[] nuevo = new String[4];
                    String[] etiquetas = { "Numero del apartamento", "Capacidad maxima", "Jefe del apartamento",
                            "Profesor del apartamento" };
                    boolean cancelado = false;
                    // Se solicitan los cuatro campos; solo numero y capacidad
                    // requieren ser enteros positivos, y el numero debe ser unico.
                    for (int f = 0; f < 4; f++) {
                        while (true) {
                            System.out.println(etiquetas[f] + " (:cancelar para volver):");
                            if (!entrada.hasNextLine()) {
                                System.out.println("Fin de entrada.");
                                return;
                            }
                            String valor = entrada.nextLine().trim();
                            if (valor.equalsIgnoreCase(":cancelar")) {
                                cancelado = true;
                                break;
                            }
                            if (valor.isEmpty()) {
                                System.out.println("ERROR: campo obligatorio.");
                                continue;
                            }
                            // Los campos 0 y 1 son numero y capacidad; los campos
                            // 2 y 3 son nombres y se aceptan como texto.
                            if (f <= 1) {
                                int numero;
                                try {
                                    numero = Integer.parseInt(valor);
                                } catch (NumberFormatException ex) {
                                    System.out.println("ERROR: escriba un entero positivo.");
                                    continue;
                                }
                                if (numero <= 0) {
                                    System.out.println("ERROR: escriba un entero positivo.");
                                    continue;
                                }
                                valor = Integer.toString(numero);
                                boolean duplicado = false;
                                // La comprobacion de duplicados solo aplica al
                                // numero del apartamento, no a su capacidad.
                                if (f == 0)
                                    for (int a = 0; a < maxApartamentos; a++)
                                        if (apartamentos[a] != null && apartamentos[a][0].equals(valor))
                                            duplicado = true;
                                if (duplicado) {
                                    System.out.println("ERROR: apartamento duplicado.");
                                    continue;
                                }
                            }
                            // Guarda el campo actual; el break solicita el siguiente.
                            nuevo[f] = valor;
                            break;
                        }
                        // Si se cancelo cualquier campo, no se guarda una fila parcial.
                        if (cancelado)
                            break;
                    }
                    // Confirma el alta solo si se completaron los cuatro campos.
                    if (cancelado)
                        System.out.println("Operacion cancelada; sin cambios.");
                    else {
                        apartamentos[libre] = nuevo;
                        System.out.println("OK: apartamento registrado.");
                    }

                    // Las opciones 2, 3 y 4 registran, eliminan o reemplazan un
                    // estudiante. El alta y la modificacion validan todos sus datos;
                    // al modificar se admite cambiarlo de apartamento.
                } else if (opcion == 2 || opcion == 3 || opcion == 4) {
                    int indice = -1;
                    if (opcion == 2) {
                        // Para dar de alta se necesita al menos un apartamento
                        // registrado antes de asignar el nuevo estudiante.
                        if (totalApartamentos == 0) {
                            System.out.println("ERROR: primero registre un apartamento.");
                            continue;
                        }
                        // Antes de pedir datos, comprueba que exista espacio tanto
                        // en algun apartamento como en el arreglo de estudiantes.
                        boolean hayPlaza = false;
                        // Un apartamento tiene plaza si su ocupacion actual es
                        // menor que la capacidad registrada.
                        for (int a = 0; a < maxApartamentos; a++)
                            if (apartamentos[a] != null && ocupacion[a] < Integer.parseInt(apartamentos[a][1]))
                                hayPlaza = true;
                        if (!hayPlaza) {
                            System.out.println("ERROR: no hay apartamentos con capacidad disponible.");
                            continue;
                        }
                        for (int e = 0; e < maxEstudiantes; e++)
                            if (estudiantes[e] == null) {
                                indice = e;
                                break;
                            }
                        if (indice == -1) {
                            System.out.println("ERROR: limite de estudiantes alcanzado.");
                            continue;
                        }
                    } else {
                        // Para modificar o eliminar, primero localiza el registro
                        // mediante la identidad, que debe coincidir exactamente.
                        System.out.println("Identidad del estudiante (:cancelar para volver):");
                        if (!entrada.hasNextLine()) {
                            System.out.println("Fin de entrada.");
                            return;
                        }
                        String identidad = entrada.nextLine().trim();
                        // Cancelar vuelve al menu; no se busca ni modifica nada.
                        if (identidad.equalsIgnoreCase(":cancelar")) {
                            System.out.println("Operacion cancelada; sin cambios.");
                            continue;
                        }
                        // La identidad es la clave usada para localizar el registro.
                        for (int e = 0; e < maxEstudiantes; e++)
                            if (estudiantes[e] != null && estudiantes[e][1].equals(identidad)) {
                                indice = e;
                                break;
                            }
                        if (indice == -1) {
                            System.out.println("ERROR: estudiante inexistente.");
                            continue;
                        }
                    }
                    if (opcion == 3) {
                        // La eliminacion requiere confirmacion explicita; cualquier
                        // respuesta distinta de SI conserva el registro.
                        System.out.println("Eliminar a " + estudiantes[indice][0] + "? Escriba SI para confirmar:");
                        if (!entrada.hasNextLine()) {
                            System.out.println("Fin de entrada.");
                            return;
                        }
                        if (entrada.nextLine().trim().equalsIgnoreCase("SI")) {
                            // Al poner la fila en null, la posicion queda disponible
                            // para una futura alta.
                            estudiantes[indice] = null;
                            System.out.println("OK: estudiante eliminado.");
                        } else
                            System.out.println("Operacion cancelada; sin cambios.");
                        continue;
                    }
                    // Alta y modificacion construyen una fila nueva completa. La
                    // fila anterior solo se sustituye despues de validar todo.
                    String[] nuevo = new String[16];
                    boolean cancelado = false;
                    System.out.println("Introduzca todos los datos. :cancelar descarta la operacion completa.");
                    for (int f = 0; f < nuevo.length; f++) {
                        // Los datos que no aplican a un estudiante cubano se
                        // completan automaticamente y no se solicitan.
                        if (f >= 7 && nuevo[2].equals("1") && (f == 8 || f == 9 || f == 10 || f == 11 || f == 15)) {
                            nuevo[f] = f == 8 ? "Cuba" : (f == 11 || f == 15 ? "0" : "");
                            continue;
                        }
                        if (f == 7 && nuevo[2].equals("2")) {
                            // Los extranjeros no usan el campo de direccion
                            // particular en este modelo.
                            nuevo[f] = "";
                            continue;
                        }
                        while (true) {
                            System.out.println(etiquetasEstudiante[f] + ":");
                            if (!entrada.hasNextLine()) {
                                System.out.println("Fin de entrada. Operacion no aplicada.");
                                return;
                            }
                            String valor = entrada.nextLine().trim();
                            // La cancelacion interrumpe el ciclo y descarta la fila
                            // nueva completa, no solo el campo actual.
                            if (valor.equalsIgnoreCase(":cancelar")) {
                                cancelado = true;
                                break;
                            }
                            if (valor.isEmpty()) {
                                System.out.println("ERROR: campo obligatorio.");
                                continue;
                            }
                            String error = "";
                            // Las validaciones dependen del campo: identidad y
                            // pasaporte unicos, nacionalidad coherente y numeros
                            // dentro de rangos validos.
                            if (f == 1) {
                                // La identidad debe tener 11 digitos; sus posiciones
                                // 2-3 indican mes y 4-5 dia de nacimiento.
                                if (!valor.matches("[0-9]{11}"))
                                    error = "identidad debe contener 11 digitos.";
                                else {
                                    int mes = Integer.parseInt(valor.substring(2, 4));
                                    int dia = Integer.parseInt(valor.substring(4, 6));
                                    try {
                                        // Usa un anio bisiesto para validar mes y dia
                                        // sin conocer aun el anio completo.
                                        LocalDate.of(2000, mes, dia);
                                    } catch (DateTimeException ex) {
                                        error = "mes o dia de identidad invalido.";
                                    }
                                    for (int e = 0; e < maxEstudiantes; e++)
                                        // Ignora el registro que se esta editando:
                                        // su identidad actual puede conservarse.
                                        if (e != indice && estudiantes[e] != null && estudiantes[e][1].equals(valor))
                                            error = "identidad duplicada.";
                                }
                            } else if (f == 8) {
                                // El campo de pais solo aplica a extranjeros y no
                                // puede identificar a Cuba con ninguna de estas formas.
                                if (valor.equalsIgnoreCase("Cuba") || valor.equalsIgnoreCase("cubano")
                                        || valor.equalsIgnoreCase("cubana"))
                                    error = "un extranjero debe tener un pais distinto de Cuba.";
                            } else if (f == 9) {
                                // Los pasaportes deben ser unicos entre extranjeros;
                                // se compara sin distinguir mayusculas/minusculas.
                                for (int e = 0; e < maxEstudiantes; e++)
                                    if (e != indice && estudiantes[e] != null && estudiantes[e][2].equals("2")
                                            && estudiantes[e][9].equalsIgnoreCase(valor))
                                        error = "pasaporte duplicado.";
                            } else if (f == 2 || f == 3 || f == 4 || f == 6 || f == 11 || f >= 12) {
                                // Estos campos son numericos: tipo, anio, apartamento,
                                // entrada al pais o una de las notas.
                                try {
                                    int numero = Integer.parseInt(valor);
                                    valor = Integer.toString(numero);
                                    // El tipo solo acepta los codigos definidos:
                                    // 1 para cubano y 2 para extranjero.
                                    if (f == 2 && numero != 1 && numero != 2)
                                        error = "tipo debe ser 1 o 2.";
                                    if (f == 3) {
                                        // El anio debe ser razonable y sus dos ultimos
                                        // digitos deben coincidir con la identidad.
                                        int anioActual = LocalDate.now().getYear();
                                        if (numero < 1900 || numero > anioActual)
                                            error = "anio de nacimiento fuera de rango (1900..actual).";
                                        else if (numero % 100 != Integer.parseInt(nuevo[1].substring(0, 2)))
                                            error = "anio completo no coincide con la identidad.";
                                        else {
                                            try {
                                                // Construye la fecha completa para
                                                // detectar dias inexistentes o futuros.
                                                LocalDate nacimiento = LocalDate.of(numero,
                                                        Integer.parseInt(nuevo[1].substring(2, 4)),
                                                        Integer.parseInt(nuevo[1].substring(4, 6)));
                                                if (nacimiento.isAfter(LocalDate.now()))
                                                    error = "fecha de nacimiento futura.";
                                            } catch (DateTimeException ex) {
                                                error = "fecha de nacimiento inexistente para ese anio.";
                                            }
                                        }
                                    }
                                    // El anio academico debe ser mayor que cero.
                                    if (f == 4 && numero < 1)
                                        error = "anio academico debe ser positivo.";
                                    if (f == 6) {
                                        // El apartamento debe existir y tener plaza;
                                        // al editar, se descuenta al propio estudiante
                                        // si permanece en el mismo apartamento.
                                        int destino = -1;
                                        // Busca por numero el apartamento seleccionado
                                        // y conserva su indice para consultar capacidad.
                                        for (int a = 0; a < maxApartamentos; a++)
                                            if (apartamentos[a] != null && apartamentos[a][0].equals(valor)) {
                                                destino = a;
                                                break;
                                            }
                                        if (destino == -1)
                                            error = "apartamento inexistente.";
                                        else {
                                            int residentes = ocupacion[destino];
                                            // Si se edita y se mantiene el apartamento,
                                            // se resta al estudiante actual antes de
                                            // comprobar si cabe en la capacidad.
                                            if (estudiantes[indice] != null && estudiantes[indice][6].equals(valor))
                                                residentes--;
                                            if (residentes >= Integer.parseInt(apartamentos[destino][1]))
                                                error = "apartamento sin capacidad disponible.";
                                        }
                                    }
                                    // La entrada al pais no puede ser anterior al
                                    // nacimiento ni posterior al anio actual.
                                    if (f == 11 && (numero < Integer.parseInt(nuevo[3])
                                            || numero > LocalDate.now().getYear()))
                                        error = "anio de entrada debe estar entre nacimiento y anio actual.";
                                    // Todos los campos desde 12 en adelante son notas,
                                    // que deben mantenerse entre 2 y 5 inclusive.
                                    if (f >= 12 && (numero < 2 || numero > 5))
                                        error = "nota debe ser un entero entre 2 y 5.";
                                } catch (NumberFormatException ex) {
                                    error = "escriba un entero valido.";
                                }
                            }
                            // Un error deja el campo sin asignar y permite volver
                            // a introducirlo; solo se guarda cuando no hay error.
                            if (!error.isEmpty()) {
                                System.out.println("ERROR: " + error);
                                continue;
                            }
                            nuevo[f] = valor;
                            break;
                        }
                        // Una cancelacion no reemplaza el registro anterior.
                        if (cancelado)
                            break;
                    }
                    if (cancelado)
                        System.out.println("Operacion cancelada; sin cambios.");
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
                        // El asterisco representa una consulta sin filtro de pais.
                        while (true) {
                            System.out.println("Pais a consultar (* para todos, :cancelar para volver):");
                            if (!entrada.hasNextLine()) {
                                System.out.println("Fin de entrada.");
                                return;
                            }
                            filtroPais = entrada.nextLine().trim();
                            if (!filtroPais.isEmpty())
                                break;
                            System.out.println("ERROR: indique un pais o *.");
                        }
                        if (filtroPais.equalsIgnoreCase(":cancelar"))
                            // No se ejecuta la consulta si se cancelo el filtro.
                            continue;
                    }
                    if (opcion == 10) {
                        boolean cancelado = false;
                        while (true) {
                            System.out.println("Mes de cumpleanios (1..12, :cancelar para volver):");
                            if (!entrada.hasNextLine()) {
                                System.out.println("Fin de entrada.");
                                return;
                            }
                            String valor = entrada.nextLine().trim();
                            // Permite cancelar la consulta sin mostrar resultados.
                            if (valor.equalsIgnoreCase(":cancelar")) {
                                cancelado = true;
                                break;
                            }
                            try {
                                mes = Integer.parseInt(valor);
                            } catch (NumberFormatException ex) {
                                // Un texto no numerico se convierte en un valor
                                // invalido para que el ciclo vuelva a pedir el mes.
                                mes = 0;
                            }
                            // Solo los meses del calendario se aceptan como filtro.
                            if (mes >= 1 && mes <= 12)
                                break;
                            System.out.println("ERROR: mes debe estar entre 1 y 12.");
                        }
                        // Evita recorrer los registros cuando se cancelo la consulta.
                        if (cancelado)
                            continue;
                    }
                    int encontrados = 0;
                    // Recorre los registros activos y descarta los que no cumplen
                    // los filtros de la consulta seleccionada.
                    for (int e = 0; e < maxEstudiantes; e++) {
                        if (estudiantes[e] == null)
                            continue;
                        String[] s = estudiantes[e];
                        // Para la opcion 5, excluye a cubanos y, si se indico un
                        // pais concreto, tambien excluye a quienes no coincidan.
                        if (opcion == 5 && (!s[2].equals("2")
                                || (!filtroPais.equals("*") && !s[8].equalsIgnoreCase(filtroPais))))
                            continue;
                        // Esta consulta solo muestra estudiantes cuya evaluacion es Mal.
                        if (opcion == 6 && evaluacionEstudiante[e] != 1)
                            continue;
                        // La fecha de nacimiento se codifica en la identidad; este
                        // filtro compara su porcion de mes con el mes solicitado.
                        if (opcion == 10 && Integer.parseInt(s[1].substring(2, 4)) != mes)
                            continue;
                        encontrados++;
                        System.out.println("Estudiante | " + s[0] + " | ID: " + s[1] + " | Apto: " + s[6]
                                + " | Pais: " + s[8] + " | Evaluacion: " + categorias[evaluacionEstudiante[e]]);
                        // Para estudiantes Mal, muestra la direccion apropiada al
                        // tipo: particular para cubanos, embajada para extranjeros.
                        if (opcion == 6)
                            System.out.println(s[2].equals("1")
                                    ? "Direccion particular: " + s[7]
                                    : "Direccion de la embajada: " + s[10]);
                        // Estas dos opciones necesitan mostrar la fecha de nacimiento.
                        if (opcion == 10 || opcion == 13)
                            System.out.println("Nacimiento: " + s[1].substring(4, 6)
                                    + "/" + s[1].substring(2, 4) + "/" + s[3]);
                        if (opcion == 13) {
                            // Completa el listado con datos academicos, informacion
                            // especifica de nacionalidad y las notas disponibles.
                            System.out.println("Carrera: " + s[5] + " | Anio academico: " + s[4]);
                            // El detalle cambia segun la nacionalidad: direccion para
                            // cubanos, pasaporte y datos de entrada para extranjeros.
                            if (s[2].equals("1"))
                                System.out.println("Direccion particular: " + s[7]);
                            else
                                System.out.println(
                                        "Pasaporte: " + s[9] + " | Embajada: " + s[10] + " | Entrada: " + s[11]);
                            System.out.println(
                                    "Notas: residencia=" + s[12] + ", apartamento=" + s[13] + ", profesor=" + s[14]
                                            + (s[2].equals("2") ? ", relaciones internacionales=" + s[15] : ""));
                        }
                    }
                    System.out.println("Estudiantes encontrados: " + encontrados);

                    // Consultas sobre apartamentos: listado por categoria (7),
                    // conteo por categoria (8), apartamentos con mas de dos estudiantes
                    // Mal (9) y listado general con responsables (14).
                } else if (opcion == 7 || opcion == 8 || opcion == 9 || opcion == 14) {
                    int filtro = -1;
                    // El filtro solo se solicita para listar o contar por categoria;
                    // las opciones 9 y 14 no necesitan ese dato.
                    if (opcion == 7 || opcion == 8) {
                        boolean cancelado = false;
                        while (true) {
                            System.out.println(
                                    "Categoria: 1 Mal, 2 Regular, 3 Bien, 4 Excelente (:cancelar para volver):");
                            if (!entrada.hasNextLine()) {
                                System.out.println("Fin de entrada.");
                                return;
                            }
                            String valor = entrada.nextLine().trim();
                            // La cancelacion interrumpe la seleccion de categoria y
                            // evita ejecutar el reporte.
                            if (valor.equalsIgnoreCase(":cancelar")) {
                                cancelado = true;
                                break;
                            }
                            try {
                                filtro = Integer.parseInt(valor);
                            } catch (NumberFormatException ex) {
                                // -1 queda fuera del rango valido y fuerza otra solicitud.
                                filtro = -1;
                            }
                            if (filtro >= 1 && filtro <= 4)
                                break;
                            System.out.println("ERROR: categoria debe estar entre 1 y 4.");
                        }
                        if (cancelado)
                            continue;
                    }
                    int encontrados = 0;
                    // Solo se cuentan apartamentos registrados; segun la opcion,
                    // tambien se filtra por categoria o por cantidad de casos Mal.
                    for (int a = 0; a < maxApartamentos; a++) {
                        // Omite las posiciones libres del arreglo.
                        if (apartamentos[a] == null)
                            continue;
                        // En opciones 7 y 8, solo se consideran apartamentos de
                        // la categoria seleccionada por el usuario.
                        if ((opcion == 7 || opcion == 8) && evaluacionApartamento[a] != filtro)
                            continue;
                        // La opcion 9 exige mas de dos estudiantes con categoria Mal.
                        if (opcion == 9 && malosApartamento[a] <= 2)
                            continue;
                        encontrados++;
                        // La opcion 8 cuenta, pero no imprime, cada apartamento;
                        // las demas opciones muestran los datos del registro.
                        if (opcion != 8)
                            System.out.println("Apartamento | " + apartamentos[a][0]
                                    + " | Ocupacion: " + ocupacion[a] + "/" + apartamentos[a][1]
                                    + " | Evaluacion: " + categorias[evaluacionApartamento[a]]
                                    + " | Estudiantes Mal: " + malosApartamento[a]
                                    + (opcion == 14
                                            ? " | Jefe: " + apartamentos[a][2] + " | Profesor: " + apartamentos[a][3]
                                            : ""));
                    }
                    System.out.println("Apartamentos encontrados: " + encontrados);

                    // Reportes resumidos: cantidad por nacionalidad (11), evaluacion
                    // general y apartamentos evaluables (12), o datos de configuracion
                    // y uso de capacidad (15).
                } else if (opcion == 11) {
                    // Los totales se calcularon al principio de esta vuelta del menu.
                    System.out.println(
                            "Cubanos: " + cubanos + " | Extranjeros: " + extranjeros + " | Total: " + totalEstudiantes);
                } else if (opcion == 12) {
                    // Los apartamentos no ocupados quedan fuera de la evaluacion,
                    // por eso se separan los evaluables de los sin evaluar.
                    System.out.println("Evaluacion de la residencia: " + categorias[evaluacionResidencia]);
                    System.out.println("Apartamentos evaluables: " + evaluables + " | Sin evaluar: "
                            + (totalApartamentos - evaluables));
                } else if (opcion == 15) {
                    // Muestra responsables y uso actual frente a los limites iniciales.
                    System.out.println("Residencia: " + configuracion[0] + " | Jefe: " + configuracion[1]
                            + " | Profesor: " + configuracion[2]);
                    System.out.println("Apartamentos: " + totalApartamentos + "/" + maxApartamentos + " | Estudiantes: "
                            + totalEstudiantes + "/" + maxEstudiantes);
                }
            }
        } catch (NumberFormatException e) {
            // Muestra la causa si un dato numerico almacenado no pudiera convertirse.
            e.printStackTrace();
        }
    }
}
