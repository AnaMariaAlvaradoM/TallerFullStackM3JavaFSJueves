package com.devsenior.llavemaestra.config;

import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.CategoriaHerramienta;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import com.devsenior.llavemaestra.model.Herramienta;
import com.devsenior.llavemaestra.model.Rol;
import com.devsenior.llavemaestra.model.Usuario;
import com.devsenior.llavemaestra.repository.AlquilerRepository;
import com.devsenior.llavemaestra.repository.HerramientaRepository;
import com.devsenior.llavemaestra.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Map<String, String> IMAGENES_LOCALES = new HashMap<>() {{
        put("Taladro percutor", "https://cdn.pixabay.com/photo/2015/11/13/10/43/drilling-machine-1038546_1280.jpg");
        put("Pulidora angular", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3b/AngleGrinder.jpg/1280px-AngleGrinder.jpg");
        put("Mezcladora de concreto", "https://images.pexels.com/photos/2333694/orange-cement-mixer.jpg");
        put("Andamio tubular", "https://upload.wikimedia.org/wikipedia/commons/thumb/3/30/Trubkov%C3%A9_le%C5%A1enie.jpg/1280px-Trubkov%C3%A9_le%C5%A1enie.jpg");
        put("Guadañadora", "https://images.pexels.com/photos/6014520/man-using-grass-cutter.jpg");
        put("Nivel láser", "https://cdn.pixabay.com/photo/2015/07/23/10/18/measuring-device-855686_1280.jpg");
        put("Compresor de aire", "https://cdn.pixabay.com/photo/2016/05/11/10/08/compressor-1378332_1280.jpg");
        put("Sierra circular", "https://cdn.pixabay.com/photo/2019/11/14/17/30/skilsaw-5166-66mm-1250w-4623181_1280.jpg");
        put("Bomba de agua", "https://cdn.pixabay.com/photo/2020/01/23/11/55/pump-pumping-station-station-4784420_1280.jpg");
        put("Carretilla", "https://cdn.pixabay.com/photo/2019/11/05/19/16/wheelbarrows-wheelbarrow-earth-4569341_1280.jpg");
        put("Manguera de jardín", "https://cdn.pixabay.com/photo/2017/07/12/18/40/hose-tube-management-garden-hose-2498377_1280.jpg");
        put("Lijadora orbital", "https://cdn.pixabay.com/photo/2021/04/22/13/58/wood-work-carpenter-sanding-machine-6195451_1280.jpg");
    }};

    private final UsuarioRepository usuarioRepository;
    private final HerramientaRepository herramientaRepository;
    private final AlquilerRepository alquilerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            HerramientaRepository herramientaRepository,
            AlquilerRepository alquilerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.herramientaRepository = herramientaRepository;
        this.alquilerRepository = alquilerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            String clave = passwordEncoder.encode("llave123");
            usuarioRepository.saveAll(List.of(
                    new Usuario("Hernán Rojas", "admin@llavemaestra.co", clave, Rol.ADMIN, true),
                    new Usuario("Pedro Salazar", "pedro@correo.com", clave, Rol.CLIENTE, true),
                    new Usuario("Diana Mejía", "diana@correo.com", clave, Rol.CLIENTE, true),
                    new Usuario("Jorge Pinzón", "jorge@correo.com", clave, Rol.CLIENTE, false)
            ));
        }

        List<Herramienta> todasLasHerramientas = List.of(
                new Herramienta(
                        "Taladro percutor",
                        CategoriaHerramienta.ELECTRICA,
                        "Taladro de 800 W para concreto, madera y metal.",
                        25000,
                        100000,
                        3,
                        IMAGENES_LOCALES.get("Taladro percutor"),
                        true
                ),
                new Herramienta(
                        "Pulidora angular",
                        CategoriaHerramienta.ELECTRICA,
                        "Pulidora de 4.5 pulgadas para corte y desbaste.",
                        22000,
                        80000,
                        2,
                        IMAGENES_LOCALES.get("Pulidora angular"),
                        true
                ),
                new Herramienta(
                        "Mezcladora de concreto",
                        CategoriaHerramienta.CONSTRUCCION,
                        "Mezcladora de bulto completo con motor eléctrico.",
                        60000,
                        300000,
                        1,
                        IMAGENES_LOCALES.get("Mezcladora de concreto"),
                        true
                ),
                new Herramienta(
                        "Andamio tubular",
                        CategoriaHerramienta.CONSTRUCCION,
                        "Cuerpo de andamio certificado de 2 metros con crucetas.",
                        15000,
                        120000,
                        4,
                        IMAGENES_LOCALES.get("Andamio tubular"),
                        true
                ),
                new Herramienta(
                        "Guadañadora",
                        CategoriaHerramienta.JARDIN,
                        "Guadañadora a gasolina de alto rendimiento para poda.",
                        35000,
                        150000,
                        2,
                        IMAGENES_LOCALES.get("Guadañadora"),
                        true
                ),
                new Herramienta(
                        "Nivel láser",
                        CategoriaHerramienta.MEDICION,
                        "Nivel láser autonivelante de líneas cruzadas.",
                        30000,
                        200000,
                        1,
                        IMAGENES_LOCALES.get("Nivel láser"),
                        false
                ),
                new Herramienta(
                        "Compresor de aire",
                        CategoriaHerramienta.ELECTRICA,
                        "Compresor de 50 litros para herramientas neumáticas.",
                        45000,
                        250000,
                        2,
                        IMAGENES_LOCALES.get("Compresor de aire"),
                        true
                ),
                new Herramienta(
                        "Sierra circular",
                        CategoriaHerramienta.ELECTRICA,
                        "Sierra circular de 7 1/4 pulgadas para corte de madera.",
                        35000,
                        150000,
                        3,
                        IMAGENES_LOCALES.get("Sierra circular"),
                        true
                ),
                new Herramienta(
                        "Bomba de agua",
                        CategoriaHerramienta.CONSTRUCCION,
                        "Bomba sumergible para drenaje y bombeo de agua.",
                        25000,
                        100000,
                        2,
                        IMAGENES_LOCALES.get("Bomba de agua"),
                        true
                ),
                new Herramienta(
                        "Carretilla",
                        CategoriaHerramienta.CONSTRUCCION,
                        "Carretilla de 90 litros con neumático inflable.",
                        12000,
                        80000,
                        5,
                        IMAGENES_LOCALES.get("Carretilla"),
                        true
                ),
                new Herramienta(
                        "Manguera de jardín",
                        CategoriaHerramienta.JARDIN,
                        "Manguera de 25 metros con boquilla ajustable.",
                        8000,
                        30000,
                        4,
                        IMAGENES_LOCALES.get("Manguera de jardín"),
                        true
                ),
                new Herramienta(
                        "Lijadora orbital",
                        CategoriaHerramienta.ELECTRICA,
                        "Lijadora orbital de 125W para acabados en madera.",
                        18000,
                        70000,
                        3,
                        IMAGENES_LOCALES.get("Lijadora orbital"),
                        true
                )
        );

        if (herramientaRepository.count() == 0) {
            herramientaRepository.saveAll(todasLasHerramientas);
        } else {
            List<Herramienta> existentes = herramientaRepository.findAll();
            List<String> nombresExistentes = existentes.stream().map(Herramienta::getNombre).toList();
            List<Herramienta> nuevas = todasLasHerramientas.stream()
                    .filter(h -> !nombresExistentes.contains(h.getNombre()))
                    .toList();

            if (!nuevas.isEmpty()) {
                herramientaRepository.saveAll(nuevas);
            }

            boolean huboCambios = false;
            for (Herramienta herramienta : existentes) {
                String imagenLocal = IMAGENES_LOCALES.get(herramienta.getNombre());
                String actual = herramienta.getImagenUrl();
                if (imagenLocal != null && (actual == null || actual.contains("loremflickr.com") || actual.startsWith("/herramientas/"))) {
                    herramienta.setImagenUrl(imagenLocal);
                    huboCambios = true;
                }
            }
            if (huboCambios) {
                herramientaRepository.saveAll(existentes);
            }
        }

        if (alquilerRepository.count() == 0) {
            LocalDate hoy = LocalDate.now();
            LocalDate hace10Dias = hoy.minusDays(10);
            LocalDate hace3Dias = hoy.minusDays(3);

            Herramienta pulidora = herramientaRepository.findByNombre("Pulidora angular")
                    .orElseThrow(() -> new RuntimeException("Pulidora angular no encontrada"));
            Usuario jorge = usuarioRepository.findByEmail("jorge@correo.com")
                    .orElseThrow(() -> new RuntimeException("Jorge Pinzón no encontrado"));

            int dias = (int) (hace3Dias.until(hace10Dias).getDays() + 1);
            int valorTotal = dias * pulidora.getPrecioDia();

            Alquiler alquilerVencido = new Alquiler(
                    pulidora,
                    jorge,
                    hace10Dias,
                    hace3Dias,
                    dias,
                    valorTotal,
                    pulidora.getDeposito(),
                    EstadoAlquiler.ENTREGADO
            );
            alquilerRepository.save(alquilerVencido);
        }
    }
}
