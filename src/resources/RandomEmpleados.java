package resources;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomEmpleados {

    private static final Random random = new Random();
    private static final String[] nombres = {"Ana", "Juan", "Pedro", "Maria", "Luis", "Carmen", "Jose", "Lucia", "Miguel", "Sofia"};
    private static final String[] apellidos = {"Garcia", "Martinez", "Lopez", "Hernandez", "Gonzalez", "Perez", "Sanchez", "Ramirez", "Torres", "Flores"};
    private static final String[] departamentos = {"Contabilidad", "Recursos Humanos", "Desarrollo", "Ventas", "Marketing"};
    private static final String[] cargos = {"Asistente Contable","Reclutador","Desarrollador","Supervisor"};

    public static List<Empleado> empleadosBigList(){
        List<Empleado> bigList = new ArrayList<>(5_000_000);
        for (int i = 0; i < 5_000_000; i++) {
            String nombre = nombres[random.nextInt(nombres.length)];
            String apellido = apellidos[random.nextInt(apellidos.length)];
            String departamento = departamentos[random.nextInt(departamentos.length)];
            String cargo = cargos[random.nextInt(cargos.length)];
            BigDecimal salario = BigDecimal.valueOf(500 + random.nextInt(1501)); // salario entre 500 y 2000
            boolean activo = random.nextBoolean();

            bigList.add(new Empleado(
                    nombre,
                    apellido,
                    random.nextBoolean() ? "M" : "F",
                    departamento,
                    cargo,
                    salario,
                    LocalDate.now().minusDays(random.nextInt(1500)),
                    activo ? null : LocalDate.now().minusDays(random.nextInt(300)),
                    activo
            ));
        }
        return bigList;
    }
}
