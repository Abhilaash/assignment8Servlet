package servlet;
// Written by David Gonzalez, April 2020
// Modified by Jeff Offutt
// Built to deploy in github with Heroku

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.util.ArrayList;

import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.*;
import javax.xml.transform.stream.*;
import org.xml.sax.*;
import org.w3c.dom.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.annotation.WebServlet;

@WebServlet(name = "showXMLData", urlPatterns = {"/xmlData"})
public class showXMLData extends HttpServlet{
  static String RESOURCE_FILE = "entries.xml";
  static final String VALUE_SEPARATOR = ";";

  static String Domain  = "";
  static String Path    = "/";
  static String Servlet = "xmlData";

  private String bestPizza = null;
  private String serviceSpeedManhattan = null;
  private String serviceSpeedBlaze = null;
  private String bestLocation = null;
  private ArrayList<String> entries;


  /** *****************************************************
   *  Overrides HttpServlet's doGet().
   *  Prints an HTML page with a blank form.
  ********************************************************* */
  @Override
  public void doGet (HttpServletRequest request, HttpServletResponse response)
         throws ServletException, IOException{
     response.setContentType("text/html");
     PrintWriter out = response.getWriter();
     if(readXML(RESOURCE_FILE)) {
       PrintHead(out);
       PrintBody(out, entries);
       PrintTail(out);
     } else {
       PrintHead(out);
       PrintError(out);
       PrintTail(out);
     }
  }

  public boolean readXML(String xml) {
        entries = new ArrayList<String>();
        Document dom;
        // Make an  instance of the DocumentBuilderFactory
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        try {
            // use the factory to take an instance of the document builder
            DocumentBuilder db = dbf.newDocumentBuilder();
            // parse using the builder to get the DOM mapping of the
            // XML file
            dom = db.parse(xml);

            Element doc = dom.getDocumentElement();

            bestPizza = getTextValue(bestPizza, doc, "bestPizza");
            if (bestPizza != null) {
                if (!bestPizza.isEmpty())
                    entries.add(bestPizza);
                else
                    entries.add("\t");
            }
            serviceSpeedManhattan = getTextValue(serviceSpeedManhattan, doc, "serviceSpeedManhattan");
            if (serviceSpeedManhattan != null) {
                if (!serviceSpeedManhattan.isEmpty())
                    entries.add(serviceSpeedManhattan);
                else
                    entries.add("\t");
            }
            serviceSpeedBlaze = getTextValue(serviceSpeedBlaze, doc, "serviceSpeedBlaze");
            if (serviceSpeedBlaze != null) {
                if (!serviceSpeedBlaze.isEmpty())
                    entries.add(serviceSpeedBlaze);
                else
                    entries.add("\t");
            }
            bestLocation = getTextValue(bestLocation, doc, "bestLocation");
            if ( bestLocation != null) {
                if (!bestLocation.isEmpty())
                    entries.add(bestLocation);
                else
                    entries.add("\t");
            }
            return true;

        } catch (ParserConfigurationException pce) {
            System.out.println(pce.getMessage());
        } catch (SAXException se) {
            System.out.println(se.getMessage());
        } catch (IOException ioe) {
            System.err.println(ioe.getMessage());
        }

        return false;
    }

  /** *****************************************************
   *  Prints the <head> of the HTML page, no <body>.
  ********************************************************* */
  private void PrintHead (PrintWriter out){
     out.println("<html>");
     out.println("");
     out.println("<head>");
     out.println("<title>XML File Persistence</title>");
     out.println("</head>");
     out.println("");
  }


  /** *****************************************************
   *  Prints the <BODY> of the HTML page
  ********************************************************* */
  private void PrintBody (PrintWriter out, String resourcePath){
    out.println("<body onLoad=\"setFocus()\">");
    out.println("<p>");
    out.println("All of the information submitted on the <a href = \"https://swe432-assign8react.herokuapp.com\">React JS front end</a>");
    out.println("</p>");
    out.println("");
    out.println(" <table>");

    try {
        out.println("  <tr>");
        out.println("   <th>Best Pizza</th>");
        out.println("   <th>Manhattan's Service Speed</th>");
        out.println("   <th>Blaze Pizza's Service Speed</th>");
        out.println("   <th>Favorite Food Place</th>");
        out.println("  </tr>");

        for (int i = 0; i < entries.size(); i++) {
          if(i % 4 == 0) {
            out.println("  <tr>");
          }
          out.println("   <td>"+entries.get(i)+"</td>");
          if(i % 4 == 0) {
            out.println("  </tr>");
          }
        }
        bufferedReader.close();
      } catch (FileNotFoundException ex) {
            ex.printStackTrace();
        } catch (IOException ex) {
            ex.printStackTrace();
        }
     out.println(" </table>");
     out.println("");
     out.println("</body>");
  }

  private void PrintError (PrintWriter out) {
    out.println("<body onLoad=\"setFocus()\">");
    out.println("<p>");
    out.println("There was an error getting all of the information submitted on the <a href = \"https://swe432-assign8react.herokuapp.com\">React JS front end</a>");
    out.println("</p>");
    out.println("</body>");
  }

  /** *****************************************************
   *  Prints the bottom of the HTML page.
  ********************************************************* */
  private void PrintTail (PrintWriter out){
     out.println("");
     out.println("</html>");
  }

  private String getTextValue(String def, Element doc, String tag) {
    String value = def;
    NodeList nl;
    nl = doc.getElementsByTagName(tag);
    if (nl.getLength() > 0 && nl.item(0).hasChildNodes()) {
        value = nl.item(0).getFirstChild().getNodeValue();
    }
    return value;
  }
}
