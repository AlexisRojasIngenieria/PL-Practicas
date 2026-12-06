package libClases.CompiladorJavacc;

import libClases.AST.NodoAST;
import libClases.AST.estructuras.TablaSimbolos;
import libClases.CompiladorJavacc.Javacc.Logical;
import libClases.GeneracionCodigo.Clausula;

import java.io.*;
import java.util.List;

public class CompiladorLogico
{
	private static boolean optimizar = true;
	private static boolean generarClausulas = true;
	
	public static void main(String[] args) 
	{
		String path = (args.length == 0 ? System.getProperty("user.dir") : args[0]);
		File workingdir = new File( path , "src/Ejecutar" );
		
		try
		{
			File mainfile = new File(workingdir, "Main.logic");
			FileInputStream fis = new FileInputStream(mainfile);
			Logical parser = new Logical(fis);

			FileOutputStream outputfile = new FileOutputStream(
			    new File(workingdir, "LogicalOutput.txt")
			);
			PrintStream stream = new PrintStream(outputfile);

			parser.token_source.setTokenStream(stream);

			TablaSimbolos tablaSimbolos = new TablaSimbolos();
			tablaSimbolos.createScope();

			NodoAST AST = parser.teoria1(tablaSimbolos);

			tablaSimbolos.deleteScope();
			
			System.out.println( "El texto es sintacticamente CORRECTO." );

			if( optimizar )
			{
				AST.optimizar();
			}
			
			
			generarAST( AST , workingdir );
			
			if( generarClausulas )
			{
				generarClausal( AST, workingdir );
			}
			
			stream.close();
			fis.close();
		} 
		catch(Error err) 
		{
			printError(workingdir, err);
		}
		catch(Exception ex) 
		{
			printError(workingdir, ex);
		}
	}
	
	private static void printError(File workingdir, Throwable e) 
	{
		try 
		{
			FileOutputStream errorfile =  new FileOutputStream(new File(workingdir, "LogicalErrors.txt"));
			PrintStream errorStream = new PrintStream(errorfile);
			errorStream.println("[File Main.logic] 1 error found:");
			errorStream.println(e.toString());
			errorStream.close();
		}
		catch(Exception ex)
		{
		}
	}
	
	private static void generarAST(NodoAST AST, File workingdir) throws Exception
	{
	    File carpetaAST = new File(workingdir, "AST");
	    if(!carpetaAST.exists())
	    {
	        carpetaAST.mkdirs();
	    }

	    File dotFile = new File(carpetaAST, "ast.dot");
	    File pngFile = new File(carpetaAST, "ast.png");

	    FileWriter fw = new FileWriter(dotFile);
	    fw.write(AST.toGraphViz());
	    fw.close();

	    ProcessBuilder pb = new ProcessBuilder(
	        "dot",
	        "-Tpng",
	        dotFile.getAbsolutePath(),
	        "-o",
	        pngFile.getAbsolutePath()
	    );

	    pb.redirectErrorStream(true);

	    Process p = pb.start();
	    p.waitFor();
	    dotFile.delete();
	}
	
	private static void generarClausal(NodoAST AST, File workingdir) throws Exception
	{
	    File claFile = new File(workingdir, "Main.cla");

	    FileWriter fw = new FileWriter(claFile);

	    List<Clausula> clausulas = AST.toClausal();

	    for(Clausula clausula : clausulas)
	    {
	        fw.write(clausula.toString());
	        fw.write("\n");
	    }

	    fw.close();
	}
}
