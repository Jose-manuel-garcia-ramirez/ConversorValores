package com.ejemplo.conversorvalores;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Trabajo de Enfoque - Programación Multimedia y Dispositivos Móviles
 * Aplicación de conversión de valores numéricos (Moneda, Tiempo, Velocidad)
 */
public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    // Componentes de la interfaz gráfica
    private EditText etValor;
    private RadioGroup rgOpciones;
    private RadioButton rbMoneda, rbTiempo, rbVelocidad;
    private Button btnCalcular, btnBorrar, btnGuardar, btnMostrar;
    private TextView tvResultado;

    // Constantes para SharedPreferences
    private static final String PREFS_NAME = "MisConversionesPrefs";
    private static final String KEY_ULTIMA_CONVERSION = "ultima_conversion";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Enlazamos las variables Java con los IDs del layout XML
        etValor = findViewById(R.id.etValor);
        rgOpciones = findViewById(R.id.rgOpciones);
        rbMoneda = findViewById(R.id.rbMoneda);
        rbTiempo = findViewById(R.id.rbTiempo);
        rbVelocidad = findViewById(R.id.rbVelocidad);

        btnCalcular = findViewById(R.id.btnCalcular);
        btnBorrar = findViewById(R.id.btnBorrar);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnMostrar = findViewById(R.id.btnMostrar);
        tvResultado = findViewById(R.id.tvResultado);

        // Asignamos el escuchador de eventos a cada botón
        btnCalcular.setOnClickListener(this);
        btnBorrar.setOnClickListener(this);
        btnGuardar.setOnClickListener(this);
        btnMostrar.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btnCalcular) {
            ejecutarCalculo();
        } else if (id == R.id.btnBorrar) {
            limpiarCampos();
        } else if (id == R.id.btnGuardar) {
            guardarUltimaConversion();
        } else if (id == R.id.btnMostrar) {
            recuperarUltimaConversion();
        }
    }

    private void ejecutarCalculo() {
        String textoIngresado = etValor.getText().toString().trim();

        // Comprobamos que el campo no esté vacío
        if (textoIngresado.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_campo_vacio), Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double valor = Double.parseDouble(textoIngresado);
            double resultado = 0;
            String mensaje = "";

            if (rbMoneda.isChecked()) {
                // Conversión de Moneda: Euros a Dólares (1 EUR = 1.08 USD)
                resultado = valor * 1.08;
                mensaje = String.format("%.2f EUR = %.2f USD", valor, resultado);
            } else if (rbTiempo.isChecked()) {
                // Conversión de Tiempo: Horas a Minutos
                resultado = valor * 60;
                mensaje = String.format("%.2f h = %.2f min", valor, resultado);
            } else if (rbVelocidad.isChecked()) {
                // Conversión de Velocidad: Km/h a m/s
                resultado = valor / 3.6;
                mensaje = String.format("%.2f Km/h = %.2f m/s", valor, resultado);
            } else {
                Toast.makeText(this, getString(R.string.error_opcion_no_seleccionada), Toast.LENGTH_SHORT).show();
                return;
            }

            tvResultado.setText("Resultado: " + mensaje);

        } catch (NumberFormatException e) {
            Toast.makeText(this, getString(R.string.error_campo_vacio), Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarCampos() {
        etValor.setText("");
        rgOpciones.clearCheck();
        tvResultado.setText(getString(R.string.txt_resultado_inicial));
    }

    private void guardarUltimaConversion() {
        String resultadoActual = tvResultado.getText().toString();
        if (resultadoActual.equals(getString(R.string.txt_resultado_inicial))) {
            Toast.makeText(this, "No hay ningún resultado para guardar.", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(KEY_ULTIMA_CONVERSION, resultadoActual);
        editor.commit();

        Toast.makeText(this, getString(R.string.msg_guardado_exito), Toast.LENGTH_SHORT).show();
    }

    private void recuperarUltimaConversion() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String ultimaConversion = prefs.getString(KEY_ULTIMA_CONVERSION, getString(R.string.msg_no_hay_guardados));

        tvResultado.setText("Guardado: " + ultimaConversion);
    }
}
