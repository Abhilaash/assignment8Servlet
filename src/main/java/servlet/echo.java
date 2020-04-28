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
         doc = db.newDocument();
         Element baseEle = doc.createElement("Form");//root element
         /*
         //create the data elements to place under root
         ele = doc.createElement("");
         ele.appendChild(doc.createTextNode());
         baseEle.appendChild(ele);

         ele = doc.createElement("");
         ele.appendChild(doc.createTextNode());
         baseEle.appendChild(ele);

         doc.appendChild(baseEle);

         //output to file
         Transformer t = TransformerFactory.newInstance().newTransformer();
         t.setOutputPorperty(OutputKeys.INDENT, "yes");//indents
         DOMSource src = new DOMSource(doc);

         StreamResults file = new StreamResult(new File("location/entries.xml"));//makes new file
         t.transform(source, file);//write data
         */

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
         //data.put(key, parameter);
         }


         out.print(new Gson().toJson(data));
         out.flush();
         out.close();

         //xml stuffs
         doc.appendChild(baseEle);

         //output to file
         Transformer t = TransformerFactory.newInstance().newTransformer();
         t.setOutputProperty(OutputKeys.INDENT, "yes");//indents
         t.setOutputProperty(OutputKeys.METHOD, "xml");
         t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
         DOMSource src = new DOMSource(doc);

         StreamResult file = new StreamResult(new FileOutputStream("/entries.xml"));//makes new file
         t.transform(src, file);//write data
         // create string from xml tree

          //
          //  TransformerFactory factory = TransformerFactory.newInstance();
          //  Transformer transformer = factory.newTransformer();
          //
          //  transformer.setOutputProperty(OutputKeys.INDENT, "yes");
          //
          // StringWriter sw = new StringWriter();
          // StreamResult result = new StreamResult(sw);
          // DOMSource source = new DOMSource(doc);
          // transformer.transform(source, result);
          // String xmlString = sw.toString();
          //
          // File file = new File("entries.xml");
          // BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file)));
          // bw.write(xmlString);
          // bw.flush();
          // bw.close();
      }catch (Exception e){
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
}
