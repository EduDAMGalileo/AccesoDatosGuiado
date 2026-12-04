package basesDatos;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class EjemploBigDecimal {

    public static void main(String[] args) {

        // EL PROBLEMA DE DOUBLE vs LA SOLUCIÓN CON BIGDECIMAL
        double d1 = 0.1;
        double d2 = 0.2;
        System.out.println("Con double:     " + (d1 + d2));

        // ¡SIEMPRE se construye con comillas (String), NUNCA con double!
        BigDecimal b1 = new BigDecimal("0.1");
        BigDecimal b2 = new BigDecimal("0.2");
        BigDecimal suma = b1.add(b2);
        System.out.println("Con BigDecimal: " + suma);


        // OPERACIONES BÁSICAS (ejemplo de un ticket con IVA y redondeo)
        BigDecimal precio = new BigDecimal("12.50");
        BigDecimal cantidad = new BigDecimal("3");
        BigDecimal descuento = new BigDecimal("2.50");
        BigDecimal factorIva = new BigDecimal("1.21");

        BigDecimal subtotal = precio.multiply(cantidad);
        BigDecimal conDescuento = subtotal.subtract(descuento);

        // Multiplicamos por el IVA y redondeamos a 2 decimales (redondeo escolar: HALF_UP)
        BigDecimal total = conDescuento.multiply(factorIva).setScale(2, RoundingMode.HALF_UP);
        System.out.println("Total factura:  " + total + " €");


        // DIVIDIR (¡cuidado, hay que indicar decimales y redondeo!)
        BigDecimal sumaNotas = new BigDecimal("22.0");
        BigDecimal numExamenes = new BigDecimal("3");

        BigDecimal media = sumaNotas.divide(numExamenes, 2, RoundingMode.HALF_UP);
        System.out.println("Nota media:     " + media);


        //COMPARAR DOS BIGDECIMAL (la trampa clásica de equals)
        BigDecimal notaA = new BigDecimal("7.5");
        BigDecimal notaB = new BigDecimal("7.50");

        // equals() compara también la cantidad de decimales ("7.5" != "7.50")
        System.out.println("¿equals?:    " + notaA.equals(notaB));

        // compareTo() compara el valor matemático: devuelve -1 (menor), 0 (igual), 1 (mayor)
        System.out.println("¿compareTo?: " + (notaA.compareTo(notaB) == 0));
    }
}