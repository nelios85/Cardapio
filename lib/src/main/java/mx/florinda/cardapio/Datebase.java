package mx.florinda.cardapio;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;

import mx.florinda.cardapio.ItemCardapio.CategoriaCardapio;

public class Datebase {
	
	public List<ItemCardapio> listaDeItensCardapio(){
		List<ItemCardapio> itens = new LinkedList<>();
		
		var refrescoDoChaves = new ItemCardapio(1L, "refresco do Chaves", 
				"Suco de limão que parece de tamarindo e tem gosto de groselha",
				CategoriaCardapio.BEBIDAS, new BigDecimal("2.99"), null);
		itens.add(refrescoDoChaves);
		return itens;
	}
}
