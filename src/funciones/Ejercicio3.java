package funciones;

import java.util.ArrayList;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.jgrapht.Graph;
import org.jgrapht.graph.SimpleDirectedGraph;
import org.jgrapht.traverse.TopologicalOrderIterator;



import us.lsi.colors.GraphColors;
import us.lsi.graphs.Graphs2;
import us.lsi.graphs.GraphsReader;






public class Ejercicio3 {
	
	// RECORD TAREA

	public record Tarea(String tarea) {
		
	    public static Tarea of(String tarea) {
	        return new Tarea(tarea);
	    }
	    public static Tarea ofFormat(String[] linea) {
	        String tarea = linea[0];
	        return new Tarea(tarea);
	    }

	    @Override
	    public String toString() {
	        return tarea;
	    }

	    // Método personalizado para obtener el valor de tarea
	    public String obtenerValorTarea() {
	        return tarea;
	    }
	}

	// RECORD Arista

	public record Arista(String tarea1, String tarea2,Integer id) {

		private static int num = 0;

		public static Arista ofFormat(String[] linea) {
			String tarea1 = linea[0];
			String tarea2 = linea[1];
			Integer id = num;
			num++;
			return new Arista(tarea1, tarea2, id);
		}

		@Override
		public String toString() {
			return String.format("Relacion-%d", id);
		}
	}
	
	// CREA GRAFO
	
	public static SimpleDirectedGraph<Tarea, Arista> Grafo_of(String ficheroLectura, String ficheroGuardar) {
    	SimpleDirectedGraph<Tarea,Arista> grafo =  
				GraphsReader.newGraph(ficheroLectura,
						Tarea::ofFormat, 
						Arista::ofFormat,
						Graphs2::simpleDirectedGraph);
		GraphColors.toDot(grafo, 
				ficheroGuardar,
				v -> v.toString(),
				a -> "Relacion " + a.id()
				);
		return grafo;
    }


	
	
	
	
	// Ejercicios resueltos

	private static List<Tarea> apartadoA(Graph<Tarea,Arista> grafo) {
    	List<Tarea> ordenTareas = new ArrayList<>();
        TopologicalOrderIterator<Tarea, Arista> iterator = new TopologicalOrderIterator<>(grafo);
        iterator.forEachRemaining(ordenTareas::add);
        
        return ordenTareas;
        
    }
	
	
	
	//funcion auxiliar porque vamos a usar recursividad
	public static List<Tarea> apartadoB(Graph<Tarea, Arista> grafo, Tarea tarea) {
		List<Tarea> ac = new ArrayList<>();
		return apartadoB(grafo, ac, tarea, tarea);
	}
	private static List<Tarea> apartadoB(Graph<Tarea, Arista> grafo, List<Tarea> ac, Tarea tarea, Tarea tareai) {
		if(!(ac.contains(tarea) ||  tarea.equals(tareai))) {
			ac.add(tarea);
		}
		List<Arista> aristas = new ArrayList<>(grafo.incomingEdgesOf(tarea));
//		Collections.reverse(aristas);// sacar primero todos los caminos y acceder posteriormente
		for (Arista ar : aristas) {
		apartadoB(grafo, ac, grafo.getEdgeSource(ar), tareai);
		}
		return ac;
	}
	
	private static void dibapartadoB(Graph<Tarea, Arista> grafo, List<Tarea> ac, String carpeta, Tarea tareai){
		GraphColors.toDot(grafo,
				carpeta ,
				a -> a.tarea(),
				c -> "Relacion" + c.id(), 
				a -> a.equals(tareai)? GraphColors.color(GraphColors.Color.magenta):
						ac.contains(a)?
							GraphColors.color(GraphColors.Color.blue) :
							GraphColors.color(GraphColors.Color.black), 
				c -> GraphColors.color(GraphColors.Color.black)
				);
	}

	
	
	//funcion auxiliar porque vamos a usar recursividad
	public static List<Tarea> apartadoCaux(Graph<Tarea, Arista> grafo, Tarea tarea) {
		return apartadoCaux(grafo, new ArrayList<>(), tarea, tarea);
	}
	private static List<Tarea> apartadoCaux(Graph<Tarea, Arista> grafo, List<Tarea> ac, Tarea tarea, Tarea tareai) {
		if(!(ac.contains(tarea) ||  tarea.equals(tareai))) {
			ac.add(tarea);
		}
		List<Arista> aristas = new ArrayList<>(grafo.outgoingEdgesOf(tarea));
		for (Arista ar : aristas) {
		apartadoCaux(grafo, ac, grafo.getEdgeTarget(ar), tareai);
		}
		return ac;
	}

	public static List<Tarea> apartadoC(Graph<Tarea, Arista> grafo) {
		HashMap<Tarea, Integer> diccionario = new HashMap<Tarea, Integer>();
		for(Tarea tarea : grafo.vertexSet()) {
			diccionario.put(tarea, apartadoCaux(grafo,tarea).size());
		}
		 List<Tarea> res = diccionario.entrySet()
	                .stream()
	                .filter(entry -> entry.getValue().equals(Collections.max(diccionario.values())))
	                .map(Map.Entry::getKey)
	                .collect(Collectors.toList());
		return res;
	}
	private static void dibapartadoC(Graph<Tarea, Arista> grafo, List<Tarea> ac, String carpeta){
		GraphColors.toDot(grafo,
				carpeta ,
				a -> a.tarea,
				c -> "Relacion" + c.id(), 
				a ->ac.contains(a)?
						GraphColors.color(GraphColors.Color.magenta) :
						GraphColors.color(GraphColors.Color.black), 
				c -> GraphColors.color(GraphColors.Color.black)
				);
	}
	


	
	
	
	// Pruebas y tests

	public static void main(String[] args) {

		// variables para pruebas
		String fichero_entrada = "src/ficheros/ejercicio3_2.txt";
		String carpeta_salida_inicial = "src/resultados/ej3_inicial.txt";
		String carpeta_salida_B = "src/resultados/ej3_B.txt";
		String carpeta_salida_C = "src/resultados/ej3_C.txt";
		
		Graph<Tarea, Arista> grafo = Grafo_of(fichero_entrada, carpeta_salida_inicial);
		// tests
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de creacion de grafo");
		System.out.println(grafo);
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado A");
		System.out.println(apartadoA(grafo)); // resultados en lista
		
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado B");
		Tarea tarea = Tarea.of("Tarea8");
		System.out.println(apartadoB(grafo, tarea)); // resultados en lista
		dibapartadoB(grafo, apartadoB(grafo, tarea), carpeta_salida_B, tarea); // resultados en el txt
		
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado C");
		System.out.println(apartadoC(grafo)); // resultados en Lista
		dibapartadoC(grafo, apartadoC(grafo), carpeta_salida_C);
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");

		
		// Probar resultados en http://www.webgraphviz.com/
	}

}
