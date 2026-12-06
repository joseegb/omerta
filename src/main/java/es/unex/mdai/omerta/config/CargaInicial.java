package es.unex.mdai.omerta.config;

import es.unex.mdai.omerta.model.InspeccionFBI;
import es.unex.mdai.omerta.model.NegocioLegal;
import es.unex.mdai.omerta.model.Sector;
import es.unex.mdai.omerta.repository.NegocioLegalRepository;
import es.unex.mdai.omerta.repository.SectorRepository;
import es.unex.mdai.omerta.service.NegocioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CargaInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private final NegocioLegalRepository negocioRepository;
    private final SectorRepository sectorRepository;
    private final NegocioService negocioService;

    public CargaInicial(NegocioLegalRepository negocioRepository,
                        SectorRepository sectorRepository,
                        NegocioService negocioService) {
        this.negocioRepository = negocioRepository;
        this.sectorRepository = sectorRepository;
        this.negocioService = negocioService;
    }

    @Override
    public void run(String... args) {
        long total = negocioRepository.count();
        if (total > 0) {
            log.info("Archivos cargados: la organización ya tiene {} negocios", total);
            return;
        }

        Sector lavanderia = sectorRepository.save(new Sector("LAVANDERIA", "Lavandería y Tintorería", "Alto flujo de efectivo diario sin inventario trazable", 3));
        Sector restaurante = sectorRepository.save(new Sector("RESTAURANTE", "Restauración y Hostelería", "Facturación por comensales difícil de auditar", 6));
        Sector construccion = sectorRepository.save(new Sector("CONSTRUCCION", "Construcción y Reformas", "Contratos públicos y sobrecostes de materiales", 7));
        Sector nightclub = sectorRepository.save(new Sector("NIGHTCLUB", "Ocio Nocturno", "Venta de entradas y bebidas en efectivo", 8));
        Sector importExport = sectorRepository.save(new Sector("IMPORT_EXPORT", "Comercio Internacional", "Contenedores portuarios y logística aduanera", 5));
        Sector taller = sectorRepository.save(new Sector("TALLER", "Talleres Mecánicos", "Reparaciones y compraventa de vehículos", 2));
        Sector arte = sectorRepository.save(new Sector("ARTE", "Galerías de Arte", "Tasaciones subjetivas de obras de alto valor", 6));
        Sector casino = sectorRepository.save(new Sector("CASINO", "Juego y Apuestas", "Fichas y premios de difícil rastreo fiscal", 9));

        negocioService.anadir(new NegocioLegal(null, "Lavandería La Pulcra", lavanderia, "Tony Soprano", 12000.0, 48000.0, 3, 4, true));
        negocioService.anadir(new NegocioLegal(null, "Pizzería Don Corleone", restaurante, "Vito C.", 25000.0, 95000.0, 7, 2, true));
        negocioService.anadir(new NegocioLegal(null, "Construcciones El Cimiento", construccion, "Frankie Carbone", 180000.0, 420000.0, 8, 5, true));
        negocioService.anadir(new NegocioLegal(null, "Club Nocturno El Terciopelo", nightclub, "Silvio Dante", 35000.0, 150000.0, 9, 1, true));
        negocioService.anadir(new NegocioLegal(null, "Importaciones El Silencio", importExport, "Paulie Gualtieri", 210000.0, 310000.0, 5, 6, true));
        negocioService.anadir(new NegocioLegal(null, "Talleres El Pistón", taller, "Christopher M.", 15000.0, 20000.0, 2, 3, true));
        negocioService.anadir(new NegocioLegal(null, "Galería de Arte El Pincel", arte, "Carmela S.", 80000.0, 110000.0, 6, null, true));
        negocioService.anadir(new NegocioLegal(null, "Hotel Mirage", restaurante, "Salvatore T.", 90000.0, 20000.0, 4, 2, false));
        negocioService.anadir(new NegocioLegal(null, "Carnicería Satriale", restaurante, "Tony Soprano", 18000.0, 35000.0, 4, 7, true));
        negocioService.anadir(new NegocioLegal(null, "Trattoria Vesuvio", restaurante, "Artie Bucco", 30000.0, 15000.0, 2, 5, true));

        NegocioLegal casinoDorado = new NegocioLegal(null, "Casino El Dorado", casino, "Silvio Dante", 120000.0, 500000.0, 8, null, true);
        casinoDorado.addInspeccion(new InspeccionFBI("Agente Harris", 9, false, "Fichas sin declarar en sala VIP", LocalDateTime.now().minusDays(15)));
        negocioService.anadir(casinoDorado);

        negocioService.anadir(new NegocioLegal(null, "Lavandería SúperLimpio", lavanderia, "Paulie Gualtieri", 5000.0, 60000.0, 9, 0, false));

        NegocioLegal lasMazas = new NegocioLegal(null, "Las Mazas", nightclub, "Isaac Moreno", 45000.0, 130000.0, 5, 4, true);
        lasMazas.addInspeccion(new InspeccionFBI("Agente Harris", 4, true, "Libros contables en regla", LocalDateTime.now().minusDays(30)));
        lasMazas.addInspeccion(new InspeccionFBI("Agente Miller", 6, true, "Alto flujo de efectivo en barra", LocalDateTime.now().minusDays(5)));
        negocioService.anadir(lasMazas);

        log.info("Red inicial creada con {} negocios y {} sectores",
                negocioRepository.count(), sectorRepository.count());
    }
}