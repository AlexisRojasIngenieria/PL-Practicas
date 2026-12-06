package libClases.Compilador;

import libClases.GeneracionCodigo.Clausula;
import libClases.AST.NodoAST;
import libClases.AST.estructuras.*;
import libClases.Compilador.Lexico.*;
import libClases.Compilador.Sintactico.AnalizadorSintactico;

import java.io.*;
import java.util.List;

public class CompiladorLogico
{
	private static boolean Optimizar = true;
	private static boolean generarClausulas = true;
	
	public static void main(String[] args) 
	{
		String path = (args.length == 0 ? System.getProperty("user.dir") : args[0]);
		File workingdir = new File( path , "src/Ejecutar" );
		
		try
		{
			FileOutputStream outputfile =  new FileOutputStream(new File(workingdir, "LogicalOutput.txt"));
			PrintStream stream = new PrintStream(outputfile);

			File mainfile = new File(workingdir, "Main.logic");
			AnalizadorLexico lexer = new AnalizadorLexico( mainfile );
			Token tk;
			do 
			{
				tk = lexer.siguienteToken();
				stream.println(tk.toString());
			} 
			while(tk.getKind() != Token.EOF);
			
			AnalizadorSintactico sintactico = new AnalizadorSintactico( mainfile );
			TablaSimbolos tablaSimbolos = new libClases.AST.estructuras.TablaSimbolos();
			
			NodoAST AST = sintactico.analizar( tablaSimbolos );
			
			System.out.println( "El texto es sintacticamente CORRECTO." );
			
			if( Optimizar )
			{
				AST.optimizar();
			}
			
			generarAST( AST, workingdir);
			
			if( generarClausulas )
			{
				generarClausal( AST, workingdir );
			}
			
			stream.close();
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
