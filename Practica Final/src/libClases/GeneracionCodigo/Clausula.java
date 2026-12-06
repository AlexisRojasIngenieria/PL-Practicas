package libClases.GeneracionCodigo;

import java.util.ArrayList;
import java.util.List;

public class Clausula
{
	private List<Literal> literales;
	
	public Clausula()
	{
		this.literales = new ArrayList<>();
	}
	
	public void addLiteral( Literal literal )
	{
		literales.add( literal );
	}
	
	public List<Literal> getLiterales()
	{
		return literales;
	}
	
	@Override
    public String toString()
    {
        String devuelve = "[";

        for(int i = 0; i < literales.size(); i++)
        {
            devuelve += literales.get(i).toString();

            if(i < literales.size() - 1)
            {
                devuelve += ", ";
            }
        }

        devuelve += "]";

        return devuelve;

    }
}
