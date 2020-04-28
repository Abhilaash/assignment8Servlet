package servlet;

import com.google.gson.Gson;

import java.io.*;//added for lowercase

import java.io.PrintWriter;
import java.io.IOException;

import java.util.HashMap;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.ServletOutputStream;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

//xml imports
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.*;
import javax.xml.transform.stream.*;
import org.xml.sax.*;
import org.w3c.dom.*;

@WebServlet(name = "echo", urlPatterns = {"/echo"})
public class echo extends HttpServlet{
  ArrayList<String> entries = new ArrayList();
  @Override
   protected void doPost  (HttpServletRequest req, HttpServletResponse res)
          throws ServletException, IOException{

     res.setContentType ("aplication/json");
     res.setHeader("Access-Control-Allow-Origin", "*");
     res.setHeader("Access-Control-Allow-Methods", "POST");
     res.setHeader("Access-Control-Allow-Headers", "*");

     PrintWriter out = res.getWriter();

     //xml stuffs
     Document doc;
     Element ele = null;
     DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
     try{
         DocumentBuilder db = dbf.newDocumentBuilder();
         Element baseEle = doc.createElement("Form");//root element

         //check if we already have information in the entries.xml, then proceed to extract and re-add the information
         if(readEntries("entries.xml")) {

           for (int i = 0; i < entries.size(); i++) {
             if(i % 4 == 0) {
               ele = doc.createElement("bestPizza");
               ele.appendChild(doc.createTextNode(entries.get(i)));
               baseEle.appendChild(ele);
             }

             if(i % 4 == 1) {
               ele = doc.createElement("serviceSpeedManhattan");
               ele.appendChild(doc.createTextNode(entries.get(i)));
               baseEle.appendChild(ele);
             }

             if(i % 4 == 2) {
               ele = doc.createElement("serviceSpeedBlaze");
               ele.appendChild(doc.createTextNode(entries.get(i)));
               baseEle.appendChild(ele);
             }

             if(i % 4 == 3) {
               ele = doc.createElement("bestLocation");
               ele.appendChild(doc.createTextNode(entries.get(i)));
               baseEle.appendChild(ele);
             }
           }
         }

         Map<String, String> data = new HashMap<String, String>();

         Map<String, String[]> parameterMap = req.getParameterMap();

         for (String key: parameterMap.keySet()) {
            int flag = 0;//flag if result is not valid
            ele = doc.createElement(key);//makes element with name of key
            if(key.equals("bestLocation")){ //input validation
               String parameter = parameterMap.get(key)[0].toLowerCase();
               if(parameter.equals("null")){
                  parameter = "Please Select an option!";
                  flag = 1;
               }
               else if(parameter.length() > 15){
                  parameter = "Cannot have more than 15 characters!";
                  flag = 1;
               }
               else if(parameter.contains("fuck") || parameter.contains("shit") || parameter.contains("hell") || parameter.contains("damn")){
                  parameter = "Cannot have bad words!";
                  flag = 1;
               }
               else if(parameter.contains("gmu")){parameter = "G M U WHAAAAT!";}//fun secret phrase trigger!
               data.put(key, parameter);
               if(flag == 1){
                  //xml
                  ele.appendChild(doc.createTextNode(""));
                  baseEle.appendChild(ele);
               }
               else{
                  //xml
                  ele.appendChild(doc.createTextNode(parameter));
                  baseEle.appendChild(ele);
               }
            }
            else{
               String parameter = parameterMap.get(key)[0];
               if(parameter.equals("null")){
                  parameter = "Please Select an option!";
                  data.put(key, parameter);
                  //xml
                  ele.appendChild(doc.createTextNode(""));//empty string
                  baseEle.appendChild(ele);
               }
               else{
                  data.put(key, parameter);
                  //xml
                  ele.appendChild(doc.createTextNode(parameter));
                  baseEle.appendChild(ele);
               }
            }
         }


         out.print(new Gson().toJson(data));
         out.flush();
         out.close();

         //xml stuffs
         doc.appendChild(baseEle);

         //output to file
         // Transformer t = TransformerFactory.newInstance().newTransformer();
         // t.setOutputProperty(OutputKeys.INDENT, "yes");//indents
         // t.setOutputProperty(OutputKeys.METHOD, "xml");
         // t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
         // DOMSource src = new DOMSource(doc);
         //
         // StreamResult file = new StreamResult(new FileOutputStream("/entries.xml"));//makes new file
         // t.transform(src, file);//write data
         // create string from xml tree


          TransformerFactory factory = TransformerFactory.newInstance();
          Transformer transformer = factory.newTransformer();

          transformer.setOutputProperty(OutputKeys.INDENT, "yes");

          StringWriter sw = new StringWriter();
          StreamResult result = new StreamResult(sw);
          DOMSource source = new DOMSource(doc);
          transformer.transform(source, result);
          String xmlString = sw.toString();

          File file = new File("entries.xml");
          BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file)));
          bw.write(xmlString);
          System.out.println(xmlString);
          bw.flush();
          bw.close();
      } catch (Exception e){
         //oops
      }
    }
    @Override
     protected void doGet  (HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException
     {

          res.setContentType ("text/html");
          PrintWriter out = res.getWriter ();

          out.println ("<HTML>");
          out.println ("<HEAD>");
          out.println ("<TITLE>Invalid request</TITLE>");
          out.println ("</HEAD>");

          out.println ("<BODY>");
          out.println ("<CENTER>");
          out.println (
           "<P>Invalid GET request: This service only accepts POST requests</P>"
          );
          out.println ("</CENTER>");
          out.println ("</BODY>");

          out.println ("</HTML>");
          out.flush();

          out.close ();

      }

      private NodeList getNodeList(Element doc, String tag) {//added method
         NodeList nl = doc.getElementsByTagName(tag);
         return nl;
      }

      private boolean readEntries(String filename) throws Exception e {
        Document doc;
        Element ele = null;
        if(file.exists()){//check if the file already exists
           System.out.println("File exists");
           try {
             // parse using the builder to get the DOM mapping of the
             // XML file
             DocumentBuilder db = dbf.newDocumentBuilder();
             doc = db.parse(filename);

             ele = doc.getDocumentElement();

             NodeList bestPizzaElements = getNodeList(ele, "bestPizza");
             NodeList manhattanElements = getNodeList(ele, "serviceSpeedManhattan");
             NodeList blazeElements = getNodeList(ele, "serviceSpeedBlaze");
             NodeList bestLocationElements = getNodeList(ele, "bestLocation");
             String bestPizza = null;//store prev information
             String serviceSpeedManhattan = null;
             String serviceSpeedBlaze = null;
             String bestLocation = null;

             while(bestPizzaElements.getLength() > 0 && bestPizzaElements.item(0).hasChildNodes()) {
               if(bestPizzaElements.getLength() > 0 && bestPizzaElements.item(0).hasChildNodes()) {
                 System.out.println("Node value is " + bestPizzaElements.item(0).getNodeType());
                 System.out.println("Is this being seen is value is " + bestPizzaElements.item(0).getFirstChild().getNodeValue());
                 bestPizza = bestPizzaElements.item(0).removeChild(bestPizzaElements.item(0).getFirstChild()).getNodeValue();
                 System.out.println("Breaks 1");
                 ele = doc.createElement("bestPizza");//makes element with name
                 System.out.println("Breaks 2");
                 ele.appendChild(doc.createTextNode(bestPizza));
                 System.out.println("Breaks 3");
                 baseEle.appendChild(ele);
                 System.out.println("Breaks 4");
               } else {
                 bestPizza = null;
               }

               if(manhattanElements.getLength() > 0 && manhattanElements.item(0).hasChildNodes()) {
                 serviceSpeedManhattan = manhattanElements.item(0).removeChild(manhattanElements.item(0).getFirstChild()).getNodeValue();
                 ele = doc.createElement("serviceSpeedManhattan");//makes element with name
                 ele.appendChild(doc.createTextNode(serviceSpeedManhattan));
                 baseEle.appendChild(ele);
                 System.out.println(serviceSpeedManhattan);
               } else {
                 serviceSpeedManhattan = null;
               }

               if(blazeElements.getLength() > 0 && blazeElements.item(0).hasChildNodes()) {
                 serviceSpeedBlaze = blazeElements.item(0).removeChild(blazeElements.item(0).getFirstChild()).getNodeValue();
                 ele = doc.createElement("serviceSpeedBlaze");//makes element with name
                 ele.appendChild(doc.createTextNode(serviceSpeedBlaze));
                 baseEle.appendChild(ele);
                 System.out.println(serviceSpeedBlaze);
               } else {
                 serviceSpeedBlaze = null;
               }

               if(bestLocationElements.getLength() > 0 && bestLocationElements.item(0).hasChildNodes()) {
                 bestLocation = bestLocationElements.item(0).removeChild(bestLocationElements.item(0).getFirstChild()).getNodeValue();
                 ele = doc.createElement("bestLocation");//makes element with name
                 ele.appendChild(doc.createTextNode(bestLocation));
                 baseEle.appendChild(ele);
                 System.out.println(bestLocation);
               } else {
                 bestLocation = null;
               }
             }
            return true;
         } /*catch (ParserConfigurationException pce) {
             System.out.println(pce.getMessage());
         }*/ catch (SAXException se) {
             System.out.println(se.getMessage());
         } catch (IOException ioe) {
             System.err.println(ioe.getMessage());
         }
       }
       return false;
      }
}
