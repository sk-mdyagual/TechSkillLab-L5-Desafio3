## Formación L5: Programación Funcional Lambdas y Stream - Desafío 3
A continuación, se presentan los resultados para la clase 2 del curso: "Formación L5: Programación Funcional Lambdas y Stream - Desafío 3".

### Resultados
1. **Calculo de estadisticas del salario: (minimo, maximo, promedio)**

    ![img.png](test/results/estadis_salario.png)


2. **Agrupar por genero y por departamento**

    ![img_1.png](test/results/group_gen_dept.png)


3. **Top 3 empleado con mas antiguedad**

    ![img_2.png](test/results/top_mas_antiguo.png)


4. **Mapa<String, Double> departamento de empleado - procentaje empleados activos**

    ![img_3.png](test/results/map_dept_porc.png)



5. **Rendimiento Stream() vs ParallelStream() (Tiempo de ejecucion)**:
Para la ejecucion de estos caso se crea la utilidad [RandomEmpleados.java](src/resources/RandomEmpleados.java) que genera una lista de 5.000.000 empleados con datos aleatorios.
   1. Salario promedio:
        - Stream(): 156 ms
        
        - ParallelStream(): 81 ms

     ![img_1.png](test/results/emp_dept_sec_parallel.png)
      
   2. Cantidad de empleados por departamento
        - Stream(): 232 ms
      
        - ParallelStream(): 170 ms
      
     ![img.png](test/results/sal_prom_sec_parallel.png)