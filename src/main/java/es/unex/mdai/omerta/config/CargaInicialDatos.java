package es.unex.mdai.omerta.config;

import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.repository.NegocioLegalRepository;
import es.unex.mdai.omerta.repository.SectorRepository;
import es.unex.mdai.omerta.service.NegocioLegalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CargaInicialDatos {

    private static final Logger log = LoggerFactory.getLogger(CargaInicialDatos.class);

    @Bean
    CommandLineRunner inicializarBaseDeDatos(SectorRepository sectorRepository,
                                             NegocioLegalRepository negocioRepository,
                                             NegocioLegalService negocioService) {
        return args -> {
            if (negocioRepository.count() > 0) {
                log.info("La base de datos ya contiene {} negocios registrados. Se omite la carga inicial.",
                        negocioRepository.count());
                return;
            }

            log.info("Iniciando carga inicial de sectores y negocios en H2...");

            Sector lavanderia = sectorRepository.save(new Sector(
                    "LAVANDERIA", "Lavandería y Tintorería",
                    "Alto flujo de efectivo diario sin inventario trazable", 3));
            Sector restaurante = sectorRepository.save(new Sector(
                    "RESTAURANTE", "Restauración y Hostelería",
                    "Facturación por comensales difícil de auditar", 6));
            Sector construccion = sectorRepository.save(new Sector(
                    "CONSTRUCCION", "Construcción y Reformas",
                    "Contratos públicos y sobrecostes de materiales", 7));
            Sector nightclub = sectorRepository.save(new Sector(
                    "NIGHTCLUB", "Ocio Nocturno",
                    "Venta de entradas y bebidas en efectivo", 8));
            Sector importExport = sectorRepository.save(new Sector(
                    "IMPORT_EXPORT", "Comercio Internacional",
                    "Contenedores portuarios y logística aduanera", 5));
            Sector taller = sectorRepository.save(new Sector(
                    "TALLER", "Talleres Mecánicos",
                    "Reparaciones y compraventa de vehículos", 2));
            Sector arte = sectorRepository.save(new Sector(
                    "ARTE", "Galerías de Arte",
                    "Tasaciones subjetivas de obras de alto valor", 6));
            Sector casino = sectorRepository.save(new Sector(
                    "CASINO", "Juego y Apuestas",
                    "Fichas y premios de difícil rastreo fiscal", 9));

            negocioService.añadir(new NegocioLegal("Lavandería La Pulcra", null, "Tony Soprano", 12000.0, 48000.0, 3, 4, true), lavanderia.getId());
            negocioService.añadir(new NegocioLegal("Pizzería Don Corleone", null, "Vito C.", 25000.0, 95000.0, 7, 2, true), restaurante.getId());
            negocioService.añadir(new NegocioLegal("Construcciones El Cimiento", null, "Frankie Carbone", 180000.0, 420000.0, 8, 5, true), construccion.getId());
            negocioService.añadir(new NegocioLegal("Club Nocturno El Terciopelo", null, "Silvio Dante", 35000.0, 150000.0, 9, 1, true), nightclub.getId());
            negocioService.añadir(new NegocioLegal("Importaciones El Silencio", null, "Paulie Gualtieri", 210000.0, 310000.0, 5, 6, true), importExport.getId());
            negocioService.añadir(new NegocioLegal("Talleres El Pistón", null, "Christopher M.", 15000.0, 20000.0, 2, 3, true), taller.getId());
            negocioService.añadir(new NegocioLegal("Galería de Arte El Pincel", null, "Carmela S.", 8000.0, 110000.0, 6, null, true), arte.getId());
            negocioService.añadir(new NegocioLegal("Hotel Mirage", null, "Salvatore T.", 90000.0, 20000.0, 4, 2, false), restaurante.getId());
            negocioService.añadir(new NegocioLegal("Carnicería Satriale", null, "Tony Soprano", 18000.0, 35000.0, 4, 7, true), restaurante.getId());
            negocioService.añadir(new NegocioLegal("Trattoria Vesuvio", null, "Artie Bucco", 30000.0, 15000.0, 2, 5, true), restaurante.getId());
            negocioService.añadir(new NegocioLegal("Casino El Dorado", null, "Silvio Dante", 120000.0, 500000.0, 8, null, true), casino.getId());
            negocioService.añadir(new NegocioLegal("Lavandería SúperLimpio", null, "Paulie Gualtieri", 5000.0, 60000.0, 9, 0, false), lavanderia.getId());
            negocioService.añadir(new NegocioLegal("Las Mazas", null, "Isaac Moreno", 45000.0, 130000.0, 5, 4, true), nightclub.getId());

            log.info("Carga inicial completada: {} sectores y {} negocios insertados.",
                    sectorRepository.count(), negocioRepository.count());
        };
    }
}