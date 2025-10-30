package funciones;

import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.Graphs;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.alg.interfaces.VertexCoverAlgorithm;
import org.jgrapht.alg.vertexcover.GreedyVCImpl;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.DefaultUndirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleDirectedGraph;
import org.jgrapht.graph.SimpleGraph;
import org.jgrapht.graph.SimpleWeightedGraph;
import org.jgrapht.util.SupplierUtil;

import funciones.Ejercicio2.Atraccion;
import funciones.Ejercicio2.Vecindad;

import org.jgrapht.alg.interfaces.VertexCoverAlgorithm;

import us.lsi.colors.GraphColors;
import us.lsi.colors.GraphColors.Color;
import us.lsi.common.Pair;
import us.lsi.graphs.Graphs2;
import us.lsi.graphs.GraphsReader;
import us.lsi.graphs.views.SubGraphView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@SuppressWarnings("unused")

public class Pruebas {

	// Creacion de records

	public record Usuario(String nombre, Double indice, Set<String> aficiones) {

		public static Usuario ofFormat(String[]formato) {
			String nombre = formato[0];
			Double indice = Double.valueOf(formato[1]);
	        Set<String> aficiones = new HashSet<>();
	        String [] h = formato[2].split(";");
	        for (String s:h) aficiones.add(s.replace("[", "").replace("]", "").trim());
			return new Usuario(nombre, indice, aficiones);
		}

		public static Usuario of(String nombre, Double indice, Set<String> aficiones) {
			return new Usuario(nombre, indice, aficiones);
		}

		public String toString() {
			return this.nombre;
		}
	}

	public record Relacion(Integer id, Double interaccion) {

		private static int num = 0;

		public static Relacion ofFormat(String[] formato) {
			Double inter = Double.parseDouble(formato[2]);
			Integer id = num;
			num++;
			return new Relacion(id, inter);
		}

		public static Relacion of(Double interaccion) {
			Double inter = interaccion;
			Integer id = num;
			num++;
			return new Relacion(id, inter);
		}

		@Override
		public String toString() {
			return "Relacion [interaccion=" + interaccion + "]";
		}
	}

	// Funciones de lectura de grafos

	private static SimpleDirectedGraph<Usuario, Relacion> Grafo_of(String file, String carpeta) {
		// Pasamos el fichero a grafo
		SimpleDirectedGraph<Usuario, Relacion> grafo = GraphsReader.newGraph(file, // fichero de datos
				Usuario::ofFormat, // factoria para construir los vertices
				Relacion::ofFormat, // factoria para crear las aristas
				Graphs2::simpleDirectedGraph); // creador del grafo

		// Exportacion del grafo

		GraphColors.toDot(grafo, carpeta, a -> a.nombre(), c -> String.valueOf(c.interaccion()),
				a -> GraphColors.color(GraphColors.Color.black), c -> GraphColors.color(GraphColors.Color.black));

		// Return de resultados
		return grafo;
	}

	// creacion de funcion que devuelve lista de vertices filtrados
	private static List<Usuario> ApartadoA(SimpleDirectedGraph<Usuario, Relacion> grafo) {

		List<Usuario> ls = new ArrayList<>();
		for (Usuario usuario : grafo.vertexSet()) {
			Double aci = 0.;
			for (Relacion arista : grafo.outgoingEdgesOf(usuario)) {
				aci += arista.interaccion();
			}
			if (grafo.outgoingEdgesOf(usuario).size() > 3 && aci / grafo.outgoingEdgesOf(usuario).size() > 2.5) {
				ls.add(usuario);
			}
		}

		return ls;
	}

	private static void dibapartadoA(SimpleDirectedGraph<Usuario, Relacion> grafo, String fichero_salida,
			List<Usuario> grafoFiltrado) {
		// dibujar grafos
		GraphColors.toDot(grafo, fichero_salida, a -> a.nombre(), // etiqueta vertices
				c -> String.valueOf(c.interaccion()), // etiqueta aristas
				a -> grafoFiltrado.contains(a) ? // colores vertices
						GraphColors.color(GraphColors.Color.blue) : GraphColors.color(GraphColors.Color.black),
				c -> grafoFiltrado.contains(grafo.getEdgeSource(c)) && grafoFiltrado.contains(grafo.getEdgeTarget(c)) ? // colores
																														// aristas
						GraphColors.color(GraphColors.Color.blue) : GraphColors.color(GraphColors.Color.black));
	}

	// APARTADO B

	public static Pair<Integer, List<Set<Usuario>>> ApartadoB(SimpleDirectedGraph<Usuario, Relacion> graph) {
		ConnectivityInspector<Usuario, Relacion> a = new ConnectivityInspector<Usuario, Relacion>(graph);
		return Pair.of(a.connectedSets().size(), a.connectedSets());
		// aplicamos el algortimo de ConnectivityInspector y devolvemos
	}

	private static int getColorOfIndex(Usuario toColor, List<Set<Usuario>> ls) {
		for (Set<Usuario> s:ls) if (s.contains(toColor)) return ls.indexOf(s);
		return 0;
	}
	
	private static void dibapartadoB(SimpleDirectedGraph<Usuario, Relacion> grafo, String fichero_salida, Pair<Integer, List<Set<Usuario>>> grafoFiltrado) {

        GraphColors.toDot(
        		grafo, 
        		fichero_salida,
        		v -> v.nombre(),
        		e -> e.interaccion().toString(),
        		v -> GraphColors.color(getColorOfIndex(v,grafoFiltrado.second())),
        		e -> GraphColors.color(getColorOfIndex(grafo.getEdgeTarget(e),grafoFiltrado.second())) 
        		);																
	}

	// APARTADO C

	public static Set<Usuario> ApartadoC(SimpleDirectedGraph<Usuario, Relacion> graph) {
		GreedyVCImpl<Usuario, Relacion> v = new GreedyVCImpl<Usuario, Relacion>(
				Graphs2.subGraph(graph, ve -> true, e -> true, Graphs2::simpleGraph));
		return v.getVertexCover();
		// aplicamos el algortimo de GreedyVCImpl y devolvemos
	}
	
	
	private static void dibapartadoC(SimpleDirectedGraph<Usuario, Relacion> grafo, String fichero_salida,Set<Usuario> grafoFiltrado) {
        GraphColors.toDot(grafo, 
        		fichero_salida,
        		v -> v.nombre(),
        		e -> e.interaccion().toString(),
        		v -> GraphColors.colorIf(Color.blue, grafoFiltrado.contains(v)),
        		e -> GraphColors.color(Color.blank) //no coloreamos la arista
        		);
	}
	
	
	// APARTADO D

	public static List<Usuario>  ApartadoD(SimpleDirectedGraph<Usuario,Relacion> graph){
		Comparator<Pair<Usuario,Double>> comparator = Comparator.comparing(Pair::second);;
		return graph.vertexSet().stream().filter(v -> (graph.incomingEdgesOf(v).size() >= 5) && v.aficiones().size() > 3 && v.indice() > 4)
				
				.map(vu -> Pair.of(vu, graph.incomingEdgesOf(vu).stream().mapToDouble(edge -> edge.interaccion()).average().getAsDouble()))

				.sorted(comparator.reversed()).limit(2).map(p -> p.first()).collect(Collectors.toList());


	}
	
	private static void dibapartadoD(SimpleDirectedGraph<Usuario, Relacion> grafo, String fichero_salida, List<Usuario> grafoFiltrado) {
        GraphColors.toDot(grafo, 
        		fichero_salida,
        		v -> v.nombre(),
        		e -> e.interaccion().toString(),
        		v -> GraphColors.colorIf(Color.blue, grafoFiltrado.contains(v)),
        		e -> GraphColors.color(Color.blank) //no coloreamos la arista
        		);
	}

	public static void main(String[] args) {

		// variables para pruebas
		String fichero_entrada = "src/ficheros/ejercicio1_1.txt";
		String carpeta_salida_inicial = "src/resultados/ej1_inicial.txt";
		String carpeta_salida_A = "src/resultados/ej1_A.txt";
		String carpeta_salida_B = "src/resultados/ej1_B.txt";
		String carpeta_salida_C = "src/resultados/ej1_C.txt";
		String carpeta_salida_D = "src/resultados/ej1_D.txt";

		SimpleDirectedGraph<Usuario, Relacion> grafo = Grafo_of(fichero_entrada, carpeta_salida_inicial);
		// tests
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de creacion de grafo");
		System.out.println(grafo);
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado A");
		System.out.println(ApartadoA(grafo));
		dibapartadoA(grafo, carpeta_salida_A, ApartadoA(grafo));
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado B");
		System.out.println(ApartadoB(grafo));
		dibapartadoB(grafo, carpeta_salida_B, ApartadoB(grafo));
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado C");
		System.out.println(ApartadoC(grafo));
		dibapartadoC(grafo, carpeta_salida_C, ApartadoC(grafo));
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");
		System.out.println("Pruebas de Apartado D");
		System.out.println(ApartadoD(grafo));
		dibapartadoD(grafo, carpeta_salida_D, ApartadoD(grafo));
		System.out.println("----------------------------------------------------------------------------------------------------------------------------------------------------------------");

		
		// Probar resultados en http://www.webgraphviz.com/
	}

}
