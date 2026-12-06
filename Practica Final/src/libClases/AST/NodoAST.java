package libClases.AST;

import java.util.ArrayList;
import java.util.List;
import libClases.GeneracionCodigo.Clausula;

public abstract class NodoAST
{
	public List<Clausula> toClausal()
    {
        return new ArrayList<>();
    }
	
    public abstract String toGraphViz();
    public abstract NodoAST optimizar();
}