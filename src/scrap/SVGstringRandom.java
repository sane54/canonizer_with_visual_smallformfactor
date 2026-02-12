/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package scrap;

import java.io.*;

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;


//import javax.swing.JFileChooser;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 *
 * @author witzg
 */
public class SVGstringRandom {
    
    static Random roll = new Random();
    
//    final JFileChooser fc = new JFileChooser
//        ("C:\\Users\\witzg\\OneDrive\\Documents\\Animation\\");

    public String remove_prefix(String text, String prefix) {
        if (text.startsWith(prefix))
                return text.substring(prefix.length(), text.length());
        System.out.println(text.substring(0,20) + 
                " does not start with " + prefix.substring(0,20));
        return text;
    }    
    
    public String SVGstringMake(int tempo) throws FileNotFoundException{
        String dir_string = "/home/piadmin/musicbox/drawings/";
        if (System.getProperty("os.name").contains("Windows")) {
            dir_string = 
                "C:\\Users\\witzg\\OneDrive\\Documents\\Animation\\";
                //"C:\\Users\\witzg\\OneDrive\\Documents\\Art\\CamScanner\\Animate\\SVG\\GEO\\";
        }
        File sf_dir = new File(dir_string);
        String[] sflist= sf_dir.list();
        Integer file_index = roll.nextInt(sflist.length);
        String file_path = dir_string + sflist[file_index];
        File file = new File(file_path);
        System.out.println("FILENAME ");
        return insert_animation(file, tempo);    
    }
    
    public String insert_animation(File f, int tempo) throws FileNotFoundException {
        System.out.println(f.getName());
        String svgText = new String();
        ArrayList<String> pathinfo = new ArrayList();
        ArrayList<String> sub_path_list = new ArrayList();
        ArrayList<String> boilerplate_list = new ArrayList();
        ArrayList<String> post_boilerplate_list = new ArrayList();
        ArrayList<String> path_list= new ArrayList();
//        Pattern sub_path_regex = 
//                Pattern.compile("((\\s*M.*?[Zz]\\s*)*(\\s*m.*?[Zz]\\s*)+)M");
        Pattern sub_path_regex = 
                Pattern.compile("(\\s*[Mm].*?[Zz]\\s*)");
        Pattern center_regex = 
                Pattern.compile("M\\s*(\\d*\\.\\d*)\\,(\\d*\\.\\d*)\\s");
        Boolean pathsignal = false;
        String new_path_string = "<path \n";
        int id_inc = 0;
        int tol = 12;
        int min = 5;
        int inc_duration = (int)60000/tempo;

        Scanner sc = new Scanner(f);
        ArrayList <String> filedata = new ArrayList();
        while (sc.hasNextLine()) filedata.add(sc.nextLine());
        for (String myline : filedata){
            if (myline.contains("<path")) {
                pathsignal = true;
                System.out.println("found start of path " + "in " + f.getName());
            }
            else if (myline.startsWith("d=")
                    || myline.contains(" d=") && pathsignal){
                myline = myline.strip();
                System.out.println("found d= ");
                myline = myline.replace("\"", " ");
                myline = remove_prefix(myline, "d=");
                while (true) {
                    Matcher matcher = sub_path_regex.matcher(myline);
                    boolean matchFound = matcher.find();
                    if(matchFound) {
                      //System.out.println("Match found");
                      sub_path_list.add(matcher.group(1));
                      myline = remove_prefix(myline, matcher.group(1));

                    } 
                    else {
                      System.out.println("Match not found");
                      break;              
                    }
                }
            }
            else if (myline.contains("/>")) {
                if(pathsignal == false){
                    boilerplate_list.add(myline);
                    continue;
                }
                pathsignal = false;
                for (String path : sub_path_list) {
                    //System.out.println(path);
                    String ctrx = "100";
                    String ctry = "100";
                    Matcher matcher2 = center_regex.matcher(path);
                    boolean matchFound2 = matcher2.find();
                    if (matchFound2) {
                        ctrx = matcher2.group(1);
                        ctry = matcher2.group(2);
                        //System.out.println(ctrx + ", "+ ctry);
                    }
                    new_path_string = 
                                "<path \nid=\"path3" + id_inc +
                                "\" fill=\"rgb(" + roll.nextInt(255) + ", "
                                                 + roll.nextInt(255) + ", "
                                                 + roll.nextInt(255) + ")\" "
                                + "\n";
                    for (String item : pathinfo) {
                        new_path_string = 
                                new_path_string + item.strip() + "\n";
                    }

                    Integer my_inc = roll.nextInt(10);
                    Integer switcher = roll.nextInt(2);
                    Integer mult = -1;
                    if (switcher == 0) mult = 1;
                    String type_string = "\"rotate\"";
                    Integer vert_trans = (roll.nextInt(tol)+ min)*mult;
                    Integer horiz_trans = (roll.nextInt(tol)+min)*mult;
                    String values_string = "values=\"0 " 
                            + ctrx + " " + ctry + "; " + 
                            vert_trans + " " + ctrx + " " + ctry + "; " + 
                            "0 " + ctrx + " " + ctry + "\"";
                    int animation_chooser = roll.nextInt(5);
                    if (animation_chooser == 0) {
                        type_string = "\"translate\"";
                        values_string = "values=\"0 0; " +
                                vert_trans + " " + horiz_trans + "; 0 0\"";
                    }
                    if (animation_chooser == 1) {
                        type_string = "\"scale\"";
                        values_string = "values=\"0 0; " + vert_trans +
                                " " + horiz_trans + "; 0 0\"";
                    }
                    if (animation_chooser == 2) {
                        type_string = "\"skewX\"";
                        values_string = "values=\"0; " + horiz_trans + "; 0\"";
                    }
                    if (animation_chooser == 3) {
                        type_string = "\"scale\"";
                        values_string = "values=\"0; " + vert_trans + "; 0\"";
                    }                            

                    String animate_string3 = 
                            "<animateTransform attributeName=\"transform\"" +
                            " attributeType=\"XML\"" + 
                            " type=" + type_string + " " + values_string + 
                            " dur=\"" + my_inc*inc_duration + "ms\"" + 
                            " repeatCount=\"indefinite\"/>";
                    new_path_string = 
                        new_path_string + "d=\"" + path.strip() + "\"\n>\n" + 
                              animate_string3 + "\n</path>";
                    id_inc++;
                    path_list.add(new_path_string);            
                }
                sub_path_list.clear();
                pathinfo.clear();
            }
            else if (myline.contains("</g>") || myline.contains("</svg>"))
                post_boilerplate_list.add(myline);
            else if (pathsignal && !myline.contains("id")) pathinfo.add(myline);
            else
                boilerplate_list.add(myline);
        }

        for (String path : boilerplate_list) 
            svgText = svgText + path + "\n";
        for (String path : path_list)
            svgText = svgText + path + "\n";
        for (String path : post_boilerplate_list)
            svgText = svgText + path + "\n";
        
        return svgText;
    }

}
