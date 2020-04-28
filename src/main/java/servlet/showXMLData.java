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
import java.util.HashMap;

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

  private String bestPizza = null;
  private String serviceSpeedManhattan = null;
  private String serviceSpeedBlaze = null;
  private String bestLocation = null;
  private ArrayList<String> entries;
  private HashMap<String, Integer> bestPizzaResponses;
  private HashMap<String, Integer> manhattanSpeedResponses;
  private HashMap<String, Integer> blazeSpeedResponses;
  private HashMap<String, Integer> bestLocationResponses;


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
        bestPizzaResponses = new HashMap();
        manhattanSpeedResponses = new HashMap();
        blazeSpeedResponses = new HashMap();
        bestLocationResponses = new HashMap();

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
            NodeList bestPizzaElements = getNodeList(doc, "bestPizza");
            NodeList manhattanElements = getNodeList(doc, "serviceSpeedManhattan");
            NodeList blazeElements = getNodeList(doc, "serviceSpeedBlaze");
            NodeList bestLocationElements = getNodeList(doc, "bestLocation");
            System.out.println("There are this many items" + bestPizzaElements.getLength());
            System.out.println("There are this many elements in item 0" + bestPizzaElements.item(0).getChildNodes().getLength());
            while(bestPizzaElements.getLength() > 0 && bestPizzaElements.item(0).hasChildNodes()) {
              if(bestPizzaElements.getLength() > 0 && bestPizzaElements.item(0).hasChildNodes()) {
                bestPizza = bestPizzaElements.item(0).removeChild(bestPizzaElements.item(0).getFirstChild()).getNodeValue();
              } else {
                bestPizza = null;
              }
              if (bestPizza != null) {
                  if (!bestPizza.isEmpty()) {
                      entries.add(bestPizza);
                      if(bestPizzaResponses.containsKey(bestPizza)) {
                        bestPizzaResponses.put(bestPizza, bestPizzaResponses.get(bestPizza) + 1);
                      } else {
                        bestPizzaResponses.put(bestPizza, 1);
                      }
                    }
                  else
                      entries.add(" ");
              }

              if(manhattanElements.getLength() > 0 && manhattanElements.item(0).hasChildNodes()) {
                serviceSpeedManhattan = manhattanElements.item(0).removeChild(manhattanElements.item(0).getFirstChild()).getNodeValue();
              } else {
                serviceSpeedManhattan = null;
              }
              if (serviceSpeedManhattan != null) {
                  if (!serviceSpeedManhattan.isEmpty()) {
                      entries.add(serviceSpeedManhattan);
                      if(manhattanSpeedResponses.containsKey(serviceSpeedManhattan)) {
                        manhattanSpeedResponses.put(serviceSpeedManhattan, manhattanSpeedResponses.get(serviceSpeedManhattan) + 1);
                      } else {
                        manhattanSpeedResponses.put(serviceSpeedManhattan, 1);
                      }
                  }
                  else
                      entries.add(" ");
              }
              if(blazeElements.getLength() > 0 && blazeElements.item(0).hasChildNodes()) {
                serviceSpeedBlaze = blazeElements.item(0).removeChild(blazeElements.item(0).getFirstChild()).getNodeValue();
              } else {
                serviceSpeedBlaze = null;
              }
              if (serviceSpeedBlaze != null) {
                  if (!serviceSpeedBlaze.isEmpty()) {
                      entries.add(serviceSpeedBlaze);
                      if(blazeSpeedResponses.containsKey(serviceSpeedBlaze)) {
                        blazeSpeedResponses.put(serviceSpeedBlaze, blazeSpeedResponses.get(serviceSpeedBlaze) + 1);
                      } else {
                        blazeSpeedResponses.put(serviceSpeedBlaze, 1);
                      }
                  }
                  else
                      entries.add(" ");
              }

              if(bestLocationElements.getLength() > 0 && bestLocationElements.item(0).hasChildNodes()) {
                bestLocation = bestLocationElements.item(0).removeChild(bestLocationElements.item(0).getFirstChild()).getNodeValue();
              } else {
                bestLocation = null;
              }
              if ( bestLocation != null) {
                  if (!bestLocation.isEmpty()) {
                      entries.add(bestLocation);
                      if(bestLocationResponses.containsKey(bestLocation)) {
                        bestLocationResponses.put(bestLocation, bestLocationResponses.get(bestLocation) + 1);
                      } else {
                        bestLocationResponses.put(bestLocation, 1);
                      }
                  }
                  else
                      entries.add(" ");
              }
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
  private void PrintBody (PrintWriter out, ArrayList<String> dataValues){
    out.println("<body>");
    out.println("<p>");
    out.println("All of the information submitted on the <a href = \"https://swe432-assign8react.herokuapp.com\">React JS front end</a>");
    out.println("</p>");
    out.println("");
    int highestNum = 0;
    for (String x : bestPizzaResponses.keySet()) {
      if(bestPizzaResponses.get(x) > highestNum) {
        highestNum = bestPizzaResponses.get(x);
        bestPizza = x;
      }
    }

    double averageWaitManhattan = 0;
    int totalCount = 0;
    for (String x : manhattanSpeedResponses.keySet()) {
        if(x.equals("fiveMinutesManhattan")) {
          averageWaitManhattan += (5 * manhattanSpeedResponses.get(x));
        }
        if(x.equals("tenMinutesManhattan")) {
          averageWaitManhattan += (10 * manhattanSpeedResponses.get(x));
        }
        if(x.equals("fifteenMinutesManhattan")) {
          averageWaitManhattan += (15 * manhattanSpeedResponses.get(x));
        }
        if(x.equals("thirtyMinutesManhattan")) {
          averageWaitManhattan += (30 * manhattanSpeedResponses.get(x));
        }

        totalCount += manhattanSpeedResponses.get(x);
    }
    averageWaitManhattan = (averageWaitManhattan / totalCount);

    double averageWaitBlaze = 0;
    totalCount = 0;
    for (String x : blazeSpeedResponses.keySet()) {
        if(x.equals("fiveMinutesBlaze")) {
          averageWaitBlaze += (5 * blazeSpeedResponses.get(x));
        }
        if(x.equals("tenMinutesBlaze")) {
          averageWaitBlaze += (10 * blazeSpeedResponses.get(x));
        }
        if(x.equals("fifteenMinutesBlaze")) {
          averageWaitBlaze += (15 * blazeSpeedResponses.get(x));
        }
        if(x.equals("thirtyMinutesBlaze")) {
          averageWaitBlaze += (30 * blazeSpeedResponses.get(x));
        }

        totalCount += blazeSpeedResponses.get(x);
    }
    averageWaitBlaze = (averageWaitBlaze / totalCount);

    highestNum = 0;
    for (String x : bestLocationResponses.keySet()) {
      if((bestLocationResponses.get(x) > highestNum) && (x != " ")) {
        highestNum = bestLocationResponses.get(x);
        bestLocation = x;
      }
    }

    out.println(" <p> Best Place to get Pizza: " + bestPizza);
    out.println(" <br>Average wait time at Manhattan: " + averageWaitManhattan + " minutes");
    out.println(" <br>Average wait time at Blaze: " + averageWaitBlaze + " minutes");
    out.println(" <br>Best Food Location: " + bestLocation + "<br></p>");

    out.println(" <table style=\"width:100%\">");

    out.println("<tr>");
    out.println("<th>Best Pizza</th>");
    out.println("<th>Manhattan's Service Speed</th>");
    out.println("<th>Blaze Pizza's Service Speed</th>");
    out.println("<th>Favorite Food Place</th>");
    out.println("</tr>");

    for (int i = 0; i < dataValues.size(); i++) {
      if(i % 4 == 0) {
        out.println("  <tr>");
      }
      out.println("   <td>"+dataValues.get(i)+"</td>");
      if(i % 4 == 3) {
        out.println("  </tr>");
      }
    }
     out.println(" </table>");
     out.println("");
     out.println("</body>");
  }

  private void PrintError (PrintWriter out) {
    out.println("<body>");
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

  private NodeList getNodeList(Element doc, String tag) {
    NodeList nl = doc.getElementsByTagName(tag);
    return nl;
  }
}
