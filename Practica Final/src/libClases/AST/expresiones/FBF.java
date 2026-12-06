package libClases.AST.expresiones;

import java.util.List;

import libClases.AST.NodoAST;
import libClases.GeneracionCodigo.Clausula;

public abstract class FBF extends NodoAST
{
    public FBF(){};
    
    @Override
    public abstract FBF optimizar();
    
    @Override
    public abstract List<Clausula> toClausal();
}