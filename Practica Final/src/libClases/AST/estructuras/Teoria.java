package libClases.AST.estructuras;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import libClases.AST.NodoAST;
import libClases.AST.expresiones.FBF;
import libClases.GeneracionCodigo.Clausula;

public class Teoria extends NodoAST
{
    private Identificador nombre;
    private List<Importacion> importaciones;
    private List<FBF> formulas;

    public Teoria( Identificador nombre , List<Importacion> importaciones , List<FBF> formulas )
    {
        this.nombre = nombre;
        this.formulas = formulas;
        this.importaciones = importaciones;
    }

    public Identificador getNombre()
    {
        return nombre;
    }

    public List<Importacion> getImportaciones()
    {
        return importaciones;
    }

    public void addImportacion( Importacion importacion )
    {
        importaciones.add( importacion );
    }

    public List<FBF> getFormulas()
    {
        return formulas;
    }

    public void addFormula( FBF formula )
    {
        formulas.add( formula );
    }
    
    @Override
    public String toGraphViz()
    {
        String dot = "digraph AST {\n";

        dot += "graph [ordering=out];\n";
        dot += "node [shape=ellipse];\n";

        dot += nombre.toGraphViz();

        int nodoRaiz = nombre.hashCode();
        String idRaiz = "\"n" + nodoRaiz + "\"";

        if( !importaciones.isEmpty() )
        {
            String nodoAnterior = idRaiz;
            int contador = 0;

            for( Importacion imp : importaciones )
            {
                for( String nombreImp : imp.getImportedList() )
                {
                    int idNodo = Objects.hash(nodoRaiz, "importacion", contador, nombreImp);
                    String nodoImportacion = "\"n" + idNodo + "\"";

                    dot += nodoImportacion
                        + " [label=\"" + nombreImp + "\"];\n";

                    dot += nodoAnterior
                        + " -> " + nodoImportacion
                        + ";\n";

                    nodoAnterior = nodoImportacion;
                    contador++;
                }
            }
        }

        if( !formulas.isEmpty() )
        {
            for( FBF formula : formulas )
            {
                dot += formula.toGraphViz();

                dot += idRaiz
                    + " -> \"n" + formula.hashCode() + "\""
                    + ";\n";
            }
        }

        dot += "}\n";

        return dot;
    }

	@Override
	public NodoAST optimizar()
	{
		for(int i = 0; i < formulas.size(); i++)
	    {
	        formulas.set(i, (FBF) formulas.get(i).optimizar());
	    }
		
		return this;
	}
	
	@Override
	public List<Clausula> toClausal()
	{
	    List<Clausula> clausulas = new ArrayList<>();

	    for(FBF formula : formulas)
	    {
	        FBF f = formula.optimizar();

	        clausulas.addAll( f.toClausal() );
	    }

	    return clausulas;
	}
}
