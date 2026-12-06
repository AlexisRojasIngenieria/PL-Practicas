package libClases.GeneracionCodigo;

import libClases.AST.expresiones.Proposicion;

public class Literal
{
	private Proposicion proposicion;
	private boolean negada = false;
	
	public Literal( Proposicion proposicion )
	{
		this.proposicion = proposicion;
	}
	
	public Literal( Proposicion proposicion , boolean negada)
	{
		this.proposicion = proposicion;
		this.negada = negada;
	}
	
	public Proposicion getProposicion()
	{
		return proposicion;
	}
	
	@Override
    public String toString()
    {
        String texto = proposicion.toString();

        if(negada)
        {
            texto = "~" + texto;
        }
        
        return texto;
    }
}
