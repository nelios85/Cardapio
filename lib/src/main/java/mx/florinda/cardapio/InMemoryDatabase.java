package mx.florinda.cardapio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;


public class InMemoryDatabase implements Database {

    private final Map<Long, ItemCardapio> itensPorId = new ConcurrentSkipListMap<>();
    private final Map<ItemCardapio, BigDecimal> auditoriaPrecos = new IdentityHashMap<>();

    public InMemoryDatabase() {
        ItemCardapio refrescoDoChaves = new ItemCardapio(1L, "Refresco do Chaves",
                "Suco de limão, que parece Tamarindo mas tem gosto de groselha",
                ItemCardapio.CategoriaCardapio.BEBIDAS, new BigDecimal("2.99"), null);
        itensPorId.put(refrescoDoChaves.id(), refrescoDoChaves);

        ItemCardapio sanduichePresunto = new ItemCardapio(2L, "Sanduíche de Presunto",
        		"O clássico sanduíche de presunto do Chaves, simples e saboroso",
        		ItemCardapio.CategoriaCardapio.PRATOS_PRINCIPAIS, new BigDecimal("5.50"), null);
        itensPorId.put(sanduichePresunto.id(), sanduichePresunto);

        ItemCardapio churrosDaDonaFlorinda = new ItemCardapio(3L, "Churros da Dona Florinda",
        		"Churros crocantes recheados com doce de leite cremoso",
        		ItemCardapio.CategoriaCardapio.SOBREMESA, new BigDecimal("4.75"), null);
        itensPorId.put(churrosDaDonaFlorinda.id(), churrosDaDonaFlorinda);

        ItemCardapio sucoDeTamarindo = new ItemCardapio(4L, "Suco de Tamarindo",
        		"Suco de tamarindo bem gelado, especial da Vila",
        		ItemCardapio.CategoriaCardapio.BEBIDAS, new BigDecimal("3.25"), null);
        itensPorId.put(sucoDeTamarindo.id(), sucoDeTamarindo);

        ItemCardapio tortaDeJamon = new ItemCardapio(5L, "Torta de Jamón",
        		"Farta fatia de torta salgada recheada com jamón e queijo",
        		ItemCardapio.CategoriaCardapio.SOBREMESA, new BigDecimal("8.90"), null);
        itensPorId.put(tortaDeJamon.id(), tortaDeJamon);
    }

    @Override
	public List<ItemCardapio> listaDeItensCardapio () {
        return new ArrayList<>(itensPorId.values());
    }

    @Override
	public Optional<ItemCardapio> itemCardapioPorId(long id) {
        return Optional.ofNullable(itensPorId.get(id));
    }

    @Override
	public boolean removerItemCardapio(Long idParaRemover) {
        ItemCardapio removed = itensPorId.remove(idParaRemover);
        return removed != null;
    }

    @Override
	public boolean alterarPrecoItemCardapio(long itemId, BigDecimal novoPreco) {
        ItemCardapio itemAntigo = itensPorId.get(itemId);
        if (itemAntigo == null) {
            return false;
        }
        ItemCardapio novoItem = itemAntigo.atlerarPreco(novoPreco);
        itensPorId.put(itemId, novoItem); // substitui o item antigo pelo novo item com o preço atualizado
        auditoriaPrecos.put(itemAntigo, novoPreco);
        return true;
    }

    public void imprimirRastroAuditoriaPreco() {
        System.out.println("\nRastro de auditoria de preços:");
        auditoriaPrecos.forEach((itemAntigo, novoPreco) -> {
            System.out.printf("- %s: %s => %s\n", itemAntigo.nome(), itemAntigo.preco(), novoPreco);
        });
        System.out.println();
    }
    
    @Override
	public void adicionaItemCardapio(ItemCardapio itemCardapio) {
    	itensPorId.put(itemCardapio.id(), itemCardapio);
    }

	@Override
	public int totalItensCardapio() {
		return 0;
	}
}
