/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package canonizer;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import static java.lang.Math.abs;
import static java.lang.Math.max;
import static java.lang.Math.sqrt;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Random;
import java.util.Scanner;
import org.apache.batik.parser.DefaultPathHandler;
import org.apache.batik.parser.ParseException;
import org.apache.batik.parser.PathParser;

/**
 *
 * @author witzg
 */
public class PathJoiner {
    

    static PathParser myParser = new PathParser();
    static String boilerplate =  "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n" + "    <svg\n" + "        version=\"1.1\"\n" + "        xmlns=\"http://www.w3.org/2000/svg\"\n" + "        xmlns:svg=\"http://www.w3.org/2000/svg\">\n" + "        <g\n" + "         transform=\"scale(1.5) translate(10,10)\"\n" + "        >\n";
    static String end_boilerplate = "  </g>\n" + "</svg>\n";
    static String path_pre_boilerplate = "<path\n" + "d=\"\n";
    static String path_post_boilerplate = "</path>\n";
    static String animate_motion_bp = "<animateMotion\n" + "      dur=\"20s\"\n" + "      repeatCount=\"indefinite\"\n" + "      path=\"M20,50 C20,-50 180,150 180,50 C180-50 20,150 20,50 z\" />\n";

static String filter_boilerplate = "<filter\n" + "   x=\"-0.0095938963\"\n" + "   width=\"1.0191878\"\n" + "   y=\"-0.0089101828\"\n" + "   height=\"1.0178204\"\n" + "   inkscape:menu-tooltip=\"Smooth rainbow colors slightly melted along the edges\"\n" + "   inkscape:menu=\"Textures\"\n" + "   inkscape:label=\"Melted Rainbow\"\n" + "   style=\"color-interpolation-filters:sRGB;\"\n" + "   id=\"filter1637\">\n" + "  <feGaussianBlur\n" + "     result=\"result8\"\n" + "     stdDeviation=\"5\"\n" + "     id=\"feGaussianBlur1625\" />\n" + "  <feTurbulence\n" + "     baseFreency=\"0.015\"\n" + "     numOctaves=\"2\"\n" + "     type=\"fractalNoise\"\n" + "     result=\"result7\"\n" + "     seed=\"20\"\n" + "     id=\"feTurbulence1627\" />\n" + "  <feComposite\n" + "     in=\"SourceGraphic\"\n" + "     operator=\"in\"\n" + "     result=\"result6\"\n" + "     in2=\"result8\"\n" + "     id=\"feComposite1629\" />\n" + "  <feComposite\n" + "     in=\"result6\"\n" + "     operator=\"arithmetic\"\n" + "     result=\"result2\"\n" + "     in2=\"result7\"\n" + "     k3=\"1\"\n" + "     id=\"feComposite1631\" />\n" + "  <feComposite\n" + "     in2=\"result6\"\n" + "     operator=\"in\"\n" + "     in=\"result2\"\n" + "     result=\"fbSourceGraphic\"\n" + "     id=\"feComposite1633\" />\n" + "  <feComposite\n" + "     in2=\"fbSourceGraphic\"\n" + "     in=\"fbSourceGraphic\"\n" + "     k2=\"2.5\"\n" + "     operator=\"arithmetic\"\n" + "     id=\"feComposite1635\" />\n" + "</filter>\n";


    public void arrange_db_paths()throws FileNotFoundException, IOException {
        int density = 10;
        Random roll = new Random();
        String end_svg = boilerplate;
        String file_path = "/home/piadmin/musicbox/new_ani_db";
        if (System.getProperty("os.name").contains("Windows"))
                file_path = "C:\\Users\\witzg\\OneDrive\\Documents\\new_ani_db";
        File file = new File(file_path);
        int paths_to_draw_limit = 100;
        int path_count = 0;
                
        while (path_count < paths_to_draw_limit)   {
            Scanner sc = new Scanner(file);
            System.out.println("path " + path_count + " starting pass thru database");
            boolean use_path = false;
            String final_path = "";
            while (sc.hasNextLine()) {
                String myline = sc.nextLine();
                //DEBUG
                //System.out.print(myline);
                if (myline.contains("id=\"path")) {
                    //DEBUG
                    //System.out.println
                    //("id: " + myline.substring(8, myline.length()-1));
                    if (roll.nextInt(density) == 0) {
                        final_path = "<path \n" + myline + "\n";
                        final_path+= "transform = \"rotate( "
                                + (-100 + roll.nextInt(200)) + " " + 
                                roll.nextInt(500)+ " " +
                                roll.nextInt(500)+ " )\"\n";
                        use_path = true;                        
                    }
                    else {
                        use_path = false;
                        final_path = "";
                    }
                    continue;
                }
                if (myline.contains("style=") && use_path) {
                    final_path = final_path + myline + "\n";
                    continue;
                }
                if (myline.contains("d=") && use_path)  {
                    final_path+=myline+"\n";
                String anitype = "skewX";
                String ani_values_string ="0; " + (roll.nextInt(60)-30) + "; 0";
                /*ADD ANIMATETRANSFORM STRING*/
                final_path+=
                  "<animateTransform attributeName=\"transform\" attributeType=\"XML\" ";
                final_path+=
                  "type=\"" + anitype + "\" values=\""+ani_values_string + "\" ";
                final_path+="dur=\""+ roll.nextInt(10) + "s\" ";
                final_path+= "repeatCount=\"indefinite\"/>\n";
                    continue;
                }
                if (myline.contains("</path>")&& use_path) {
                    final_path+=myline +"\n";
                    end_svg+=final_path;
                    use_path=false;
                    final_path="";
                    path_count++;
                    //System.out.println("path_count:" +path_count);
                    if (path_count>paths_to_draw_limit) break;
                }
            }
        }
//        /*ADD ANIMATE MOTION ON A PATH*/
//        String anim_path="\n<animateMotion ";
//        int x_lim = 1000;
//        int y_lim = 500;
//        anim_path+="dur=\""+ (10 + roll.nextInt(40)) + "s\" ";
//        anim_path+= "repeatCount=\"indefinite\" \n";
//        anim_path+= "path=\"M" + roll.nextInt(1000) + "," + 
//            roll.nextInt(500) + " c" +
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            roll.nextInt(x_lim)+","+ roll.nextInt(y_lim) +" "+
//            "z\"";
//        anim_path+= "/>\n";
//        end_svg = end_svg + anim_path;
        end_svg = end_svg + end_boilerplate;
        //DEBUG
        //System.out.println(end_svg);
        writeStringToFile(end_svg, 
                "animate");        
    }
    public void coatScreen()throws FileNotFoundException, IOException {
        int density = 10;
        Random roll = new Random();
        String end_path = boilerplate + path_pre_boilerplate;
        String file_path = "C:\\Users\\witzg\\OneDrive\\Documents\\new_ani_db";
        File file = new File(file_path);
        
        ArrayList <String> filedata = new ArrayList();
        int x_cursor = 10;
        int y_cursor = 10;
        int x_limit = 800;
        int y_limit = 500;
        int x_variance = 40;
        int y_variance = 40;
        int x_inc = 20;
        int y_inc = 20;
        int size_limit = 100;
                
        while (x_cursor < x_limit - x_inc || y_cursor < y_limit - y_inc)   {
            Scanner sc = new Scanner(file);
            System.out.println("starting pass thru database");
            while (sc.hasNextLine()) {
                String myline = sc.nextLine();
                //DEBUG
                //System.out.print(myline);
                if (!myline.contains("d=")) continue;
                /* The block below gives you the option to do something w id,
                   but for now, we just continue*/
                if (myline.contains("id=\"path")) {
                    //DEBUG
                    //System.out.println
                    //("id: " + myline.substring(8, myline.length()-1));
                    continue;
                }
                /*Use density measure to skip certain lines */
                if (roll.nextInt(density) != 0)  {
                    //System.out.println("Failed roll");
                    continue;
                }
                //DEBUG
                //System.out.println("start parsing");
                myline = myline.substring(3, myline.length()-2);

                ArrayList path_results = parsePath(myline);
                if ((float)path_results.get(4) > size_limit
                    || (float)path_results.get(5) > size_limit)
                    continue;  
                //DEBUG
                //System.out.println(myline);
                System.out.println("coat Screen at " + x_cursor + ", " + y_cursor);
                myline=
                  myline.replaceAll(
                          "[Mm]\\s*-*\\d+\\.*\\d+,-*\\d+\\.*\\d*",
                          " ");
                myline = myline.replaceAll("z", " ");
                int x_coord = x_cursor - roll.nextInt(x_variance);
                int y_coord = y_cursor - roll.nextInt(y_variance);
                myline = "M "+ x_coord+","+ y_coord + myline;  
                if (x_cursor >= x_limit - x_inc && y_cursor >= y_limit - y_inc) break;
                if (x_cursor > x_limit) {
                    x_cursor = 10;
                    y_cursor+=y_inc;
                }
                else x_cursor+=x_inc;
                if (y_cursor > y_limit) y_cursor = 10;
                
            
                end_path+=myline;
                
            }
        }
        end_path = end_path + "\">" +
            path_post_boilerplate + end_boilerplate;
        //DEBUG
        System.out.println(end_path);
        writeStringToFile(end_path, 
                "animate"); 
        
    }
        
    
    public void singleCurveArt() throws FileNotFoundException, IOException {
        int path_limit = 20000;
        int density = 100;
        Random roll = new Random();
        String end_path = boilerplate + path_pre_boilerplate;
        String file_path = "C:\\Users\\witzg\\OneDrive\\Documents\\arny_ani_db";
        File file = new File(file_path);
        Scanner sc = new Scanner(file);
        ArrayList <String> filedata = new ArrayList();
        Boolean chain_path = true;
        Boolean coat_screen = false;
        int count = 0;
        float lastx = 500;
        float lasty = 500;
        int x_cursor = 10;
        int y_cursor = 10;
        System.out.println("adding lines to filedata");
        while (sc.hasNextLine()) filedata.add(sc.nextLine());
        
        while (count < path_limit)   {
            System.out.println("starting pass thru database");
            for (String myline : filedata){
                //DEBUG
                //System.out.print(myline);
                if (!myline.contains("d=")) continue;
                /* The block below gives you the option to do something w id,
                   but for now, we just continue*/
                if (myline.contains("id=\"path")) {
                    //DEBUG
                    //System.out.println
                    //("id: " + myline.substring(8, myline.length()-1));
                    continue;
                }
                /*Use density measure to skip certain lines */
                if (roll.nextInt(density) != 0)  {
                    System.out.println("Failed roll");
                    continue;
                }
                //DEBUG
                //System.out.println("start parsing");
                myline = myline.substring(3, myline.length()-2);

                ArrayList path_results = parsePath(myline);
                if ((float)path_results.get(4) > 30
                    || (float)path_results.get(5) > 30)
                    continue;  
                //DEBUG
                System.out.println(myline);
                if (chain_path) {
                    myline=
                      myline.replaceAll(
                              "[Mm]\\s*-*\\d+\\.*\\d+,-*\\d+\\.*\\d*",
                              "M "+lastx+","+lasty);
                    //DEBUG
                    //System.out.println("lastx, lasty" + lastx + ", " + lasty);
                    PathPointArray my_points = new PathPointArray();
                    myParser.setPathHandler(my_points);
                    my_points.setOrigin(lastx, lasty);
                    myParser.parse(myline);
                    ArrayList<Point> results = my_points.returnVal();
                    /* NOT SURE WHAT THIS DOES
                    float score = 0;
                    for (Point p : results) {
                        if (p.distance_score > score) score = p.distance_score;
                        System.out.println("best score is : " + p.distance_score);
                        System.out.println
                           ("for point: " + p.x_value + ", " + p.y_value);
                    }
                    for (Point p : results) {
                        if (p.distance_score == score) {
                            lastx = p.x_value;
                            lasty = p.y_value;
                            break;
                        }
                    } 
                    */
                    Point pp = results.get(roll.nextInt(results.size()-1));
                    lastx = pp.x_value;
                    lasty = pp.y_value;
                }
                else if (coat_screen) {
                    System.out.println("coat Screen at " + x_cursor + ", " + y_cursor);
                    myline=
                      myline.replaceAll(
                              "[Mm]\\s*-*\\d+\\.*\\d+,-*\\d+\\.*\\d*",
                              " ");
                    myline = myline.replaceAll("z", " ");
                    int x_coord = x_cursor - roll.nextInt(30);
                    int y_coord = y_cursor - roll.nextInt(30);
                    myline = "M "+x_cursor+","+y_cursor + myline;  
                    if (x_cursor > 700) {
                        x_cursor = 10;
                        y_cursor+=30;
                    }
                    else x_cursor+=30;
                    if (y_cursor > 800) y_cursor = 10;
                }
                else { /*Path Flowers*/
                    if(count > 0)
//                    myline=myline.replaceAll
//                      ("[Mm]\\s*-*\\d+\\.*\\d*,-*\\d+\\.*\\d*", "");
                    myline=myline.replaceAll
                        ("[Mm]\\s*-*\\d+\\.*\\d+,-*\\d+\\.*\\d+", "");
                    /*Use this bad regex match line below for multiple flowers
                    myline=myline.replaceAll
                        ("[Mm]\\s*-*\\d+\\.\\d+,-*\\d+\\.\\d+", "");
                    */
                    /*Additionally if You want to eliminate z chars 
                        myline=myline.replace("z", "");
                    - but it has no effect */
                }
                end_path+=myline;
                count++;
                if (count == path_limit) break;
            }
        }
        end_path = end_path + "\">" +
                path_post_boilerplate + end_boilerplate;
        //DEBUG
        System.out.println(end_path);
        writeStringToFile(end_path, 
                "animate"); 
    }
    
    public ArrayList parsePath(String myPath) {
        PathDimensionCalculator myph = new PathDimensionCalculator();
        myParser.setPathHandler(myph);
        myParser.parse(myPath);
        ArrayList results = myph.returnVal();
        return results;
    }
    
    public final void writeStringToFile(String str, String f_string) 
     throws IOException {
       String dir_string = "/home/piadmin/musicbox/displayq/";
       if (System.getProperty("os.name").contains("Windows")) {
         dir_string = ".\\displayq\\";
        }

       Date today = new Date(System.currentTimeMillis());
       SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("MM-dd-yyyy-HH-mm-ss");
       String dateString = DATE_FORMAT.format(today);
//       File q_dir = new File(dir_string);
//       String[] qlist= q_dir.list();
//       for (String f_str : qlist){
//           
//       }
       BufferedWriter writer = 
           new BufferedWriter(new FileWriter(dir_string + f_string+dateString + ".svg"));
       writer.write(str);
       writer.close();
   }
    
    public void animatedMultiPathArt() throws FileNotFoundException, IOException {
        int path_limit = 10000;
        int density = 100;
        Random roll = new Random();
        String my_svg = boilerplate;
        String file_path = "C:\\Users\\witzg\\OneDrive\\Documents\\arny_ani_db";
        File file = new File(file_path);
        Scanner sc = new Scanner(file);
        ArrayList <String> filedata = new ArrayList();
        int count = 0;
        float lastx = 500;
        float lasty = 500;
        int angle = 0;
        /*GET FILE LINE ARRAY*/
        while (sc.hasNextLine()) filedata.add(sc.nextLine());
        /*ADD g ELEMENT ANIMATION*/
        my_svg+=animate_motion_bp;
        /* ADD PATHS*/
        while (count < path_limit)   {
            for (String myline : filedata){
                String end_path = path_pre_boilerplate;
                //DEBUG
                //System.out.print(myline);
                if (!myline.contains("d=")) continue;
                if (myline.contains("id=\"path")) {
                    //System.out.println("id: " + myline.substring(8, myline.length()-1));
                    continue;
                }
                if (roll.nextInt(density) != 0) continue;
                //DEBUG
                //System.out.println("start parsing");
                myline = myline.substring(3, myline.length()-2);
                //DEBUG
                //System.out.println(myline);
                ArrayList path_results = parsePath(myline);
                /*The "if" clause below imposes a size contstraint on xy
                  dimensions in terms of units. 
                */
                if ((float)path_results.get(4) < 10
                    && (float)path_results.get(5) < 10)
                    continue;                
                myline=
                  myline.replaceAll(
                          "[Mm]\\s*-*\\d+\\.*\\d+,-*\\d+\\.*\\d*",
                          "m "+lastx+","+lasty);
                //System.out.println("lastx, lasty" + lastx + ", " + lasty);

                PathPointArray my_points = new PathPointArray();
                myParser.setPathHandler(my_points);
                my_points.setOrigin(lastx, lasty);
                myParser.parse(myline);
                ArrayList<Point> results = my_points.returnVal();
                if (results.size()<2) continue;
                //System.out.println(results.size());
                Point pp = results.get(roll.nextInt(results.size()-1));
                if (roll.nextInt(20)!=0) pp = results.get(0);                
                lastx = pp.x_value;
                lasty = pp.y_value;
                end_path+=myline;
                end_path = end_path.concat("\" ");
                //CALCULATE FILL
//                String fill_string = "fill=\"rgb(" + roll.nextInt(255) + ", "
//                                                 + roll.nextInt(255) + ", "
//                                                 + roll.nextInt(255) + ")\" ";
//                end_path+=fill_string;
                //ROTATION 
//                angle = (angle + roll.nextInt(180))%360;
                angle = (angle + 90)%360;
                String rotation_string = " transform = \"rotate("
                        + angle + " "  + pp.x_value + " " + pp.y_value + ")\" ";
                end_path+=rotation_string;
                end_path+="> ";
                /*ADD ANIMATION*/
                /*USE THESE LINES TO CHANGE ANIMATE TRANSFORM TYPE */
//                String anitype = "scale";
//                String ani_values_string ="0 0; -40 60; 0 0";
                /*OR */
                String anitype = "skewX";
                String ani_values_string ="0; 30; 0";
//                /*ADD ANIMATETRANSFORM STRING*/
//                end_path+=
//                  "<animateTransform attributeName=\"transform\" attributeType=\"XML\" ";
//                end_path+=
//                  "type=\"" + anitype + "\" values=\""+ani_values_string + "\" ";
//                end_path+="dur=\""+ roll.nextInt(5) + "s\" ";
//                end_path+= "repeatCount=\"indefinite\"/>\n";
//                /*ADD ANIMATE MOTION ON A PATH*/
//                end_path+="\n<animateMotion ";
//                end_path+="dur=\""+ (1 + roll.nextInt(4)) + "s\" ";
//                end_path+= "repeatCount=\"indefinite\" \n";
//                end_path+= "path=\"M" + lastx + "," + lasty + " c" +
//                        roll.nextInt(50)+","+ roll.nextInt(50) +" "+
//                        roll.nextInt(50)+","+ roll.nextInt(50) +" "+
//                        roll.nextInt(50)+","+ roll.nextInt(50) +"z\" />\n"; 
                /*WRAP UP PATH*/
                end_path = end_path.concat(path_post_boilerplate);
                my_svg = my_svg + end_path;
                count++;
                //DEBUG
                //System.out.println(count);
                if (count == path_limit) break;
            }
        }
        my_svg = my_svg + end_boilerplate;
        //DEBUG
        //System.out.println(my_svg);
        writeStringToFile(my_svg, 
                "animate"); 
    }
}

class PathDimensionCalculator extends DefaultPathHandler {
    static float endx;
    static float endy;
    static float startx;
    static float starty;
    static float pos_x;
    static float neg_x;
    static float pos_y;
    static float neg_y;
    static float   v_dimension;
    static float   h_dimension;
    static float h_midpoint;
    static float v_midpoint;
    static boolean begins_wM;
    
    @Override
    public void startPath()  {
        startx=0;
        starty=0;
        endx = 0;
        endy = 0;
        pos_x=0;
        neg_x=0;
        pos_y=0;
        neg_y=0;
        begins_wM = false;
    }

    @Override
    public void movetoAbs(float x, float y) throws ParseException {
//        System.out.println("Move start point to " + x + ", " + y);
        endx=x;
        endy=y;
        startx=x;
        starty=y;
        pos_x=0;
        neg_x=0;
        pos_y=0;
        neg_y=0;
        begins_wM = true;
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }
    
    @Override
    public void movetoRel(float x, float y) throws ParseException {
//        System.out.println("Move x " + x + " from " + endx);
//        System.out.println("Move y " + y + " from " + endy);
        if (begins_wM) {
            if(x>=0.0) pos_x+=x;
            else neg_x+=abs(x);
            if(y>=0.0) pos_y+=y;
            else neg_y+=abs(y);
            endx+=x;
            endy+=y;
        }
        else {
            startx = x;
            starty = y;
            endx = x;
            endy = y;
            pos_x=0;
            neg_x=0;
            pos_y=0;
            neg_y=0;
            begins_wM = true;
        }
       
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }

    @Override
    public void linetoRel(float x, float y) throws ParseException {
//        System.out.println("Move x " + x + " from " + endx);
//        System.out.println("Move y " + y + " from " + endy);
        endx+=x;
        endy+=y;
        if(x>=0.0) pos_x+=x;
        else neg_x+=abs(x);
        if(y>=0.0) pos_y+=y;
        else neg_y+=abs(y);  
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }

    @Override
    public void linetoAbs(float x, float y) throws ParseException {
//        System.out.println("Move endpoint to " + x + ", " + y);
        endx=x;
        endy=y;
        pos_x=0;
        neg_x=0;
        pos_y=0;
        neg_y=0;
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }
    
    
    @Override
    public void linetoHorizontalRel(float x) throws ParseException {
//        System.out.println("Move x " + x + " from " + endx);
        endx+=x;
        if(x>=0.0) pos_x+=x;
        else neg_x+=abs(x);
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }

    @Override
    public void linetoHorizontalAbs(float x) throws ParseException {
//        System.out.println("Move x endpoint val to " + x);
        endx=x;
        pos_x=0;
        neg_x=0;
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }

    @Override
    public void linetoVerticalRel(float y) throws ParseException {
//        System.out.println("Move y " + y + " from " + endy);
        endy+=y;
        if(y>=0.0) pos_y+=y;
        else neg_y+=abs(y);  
//        System.out.println("new endpoint = " + endx + ", " + endy);
//        System.out.println();
    }

    @Override
    public void linetoVerticalAbs(float y) throws ParseException {
        //System.out.println("Move y endpoint val to " + y);
        endy+=y;
        pos_y=0;
        neg_y=0;
        //System.out.println("new endpoint = " + endx + ", " + endy);
        //System.out.println();
    }
    
    @Override
    public void curvetoCubicRel(float x1, float y1, 
                                float x2, float y2,
                                float x,  float y) throws ParseException{
        //System.out.println("Move x " + x + " from " + endx);
        //System.out.println("Move y " + y + " from " + endy);
        endx+=x;
        endy+=y;
        if(x >= 0.0) pos_x+=x;
        else neg_x+=abs(x);
        if(y >= 0.0) pos_y+=y;
        else neg_y+=abs(y);  
        //System.out.println("new endpoint = " + endx + ", " + endy);
        //System.out.println();
    }
    
    
    @Override
    public void endPath() {
//        System.out.println("startpoint " + startx + ", " + starty);
//        System.out.println("endpoint " + endx + ", " + endy);

        v_dimension = max(pos_y, neg_y);
        h_dimension = max(pos_x, neg_x);
        
//        System.out.println("vertical: " + v_dimension + " horiz: " + h_dimension);
//        System.out.println("posx: " + pos_x + " negx: " + neg_x );
//        System.out.println("posy: " + pos_y + " negy: " + neg_y );
    }
    
    public ArrayList returnVal() {
        ArrayList myTuple = new ArrayList();
        myTuple.add(startx);
        myTuple.add(starty);
        myTuple.add(endx);
        myTuple.add(endy);
        myTuple.add(v_dimension);
        myTuple.add(h_dimension);
        h_midpoint = (float) (starty + .5*h_dimension);
        v_midpoint = (float) (startx + .5*v_dimension);
        myTuple.add(h_midpoint);
        myTuple.add(v_midpoint);
        myTuple.add(pos_x);
        myTuple.add(neg_x);
        myTuple.add(pos_y);
        myTuple.add(neg_y);
        return myTuple;
    }
    
}

class PathPointArray extends DefaultPathHandler {
    ArrayList<Point> points_in_path = new ArrayList();
    static Point origin = new Point();
    static Point cursor = new Point();
    
    public ArrayList returnVal() {
        //DEBUGS
        //for (Point p : points_in_path) {
           //System.out.println("array point: " + p.x_value + ", " + p.y_value);
        //}
        return points_in_path;
    }
    
    public void setOrigin(float x, float y) {
        origin.x_value = x;
        origin.y_value = y;
        //System.out.println("origin: " + origin.x_value + ", " + origin.y_value);
    }
    
    @Override
    public void movetoRel(float x, float y) throws ParseException {
        cursor.x_value = origin.x_value;
        cursor.y_value = origin.y_value;
        //System.out.println("new cursor: " + cursor.x_value + ", " + cursor.y_value);
        //System.out.println(" should equal origin: " + origin.x_value + ", " + origin.y_value);
        Point p = new Point();
        p.x_value = cursor.x_value;
        p.y_value = cursor.y_value;
        p.x_distance_from_origin = cursor.x_distance_from_origin;
        p.y_distance_from_origin = cursor.y_distance_from_origin;
        p.distance_score = 
            (float) (sqrt(p.x_distance_from_origin *p.x_distance_from_origin) 
            + (p.y_distance_from_origin * p.y_distance_from_origin));
        points_in_path.add(p);   
    }
    
    @Override
    public void movetoAbs(float x, float y) throws ParseException {
        cursor.x_value = origin.x_value;
        cursor.y_value = origin.y_value;
        //System.out.println("new cursor: " + cursor.x_value + ", " + cursor.y_value);
        //System.out.println(" should equal origin: " + origin.x_value + ", " + origin.y_value);
        Point p = new Point();
        p.x_value = cursor.x_value;
        p.y_value = cursor.y_value;
        p.x_distance_from_origin = cursor.x_distance_from_origin;
        p.y_distance_from_origin = cursor.y_distance_from_origin;
        p.distance_score = 
            (float) (sqrt(p.x_distance_from_origin *p.x_distance_from_origin) 
            + (p.y_distance_from_origin * p.y_distance_from_origin));
        points_in_path.add(p);         
    }
    
    @Override
    public void curvetoCubicRel(float x1, float y1, 
                                float x2, float y2,
                                float x,  float y) throws ParseException{
        cursor.x_value+=x;
        cursor.y_value+=y;
        cursor.x_distance_from_origin = abs(cursor.x_value - origin.x_value);
        cursor.y_distance_from_origin = abs(cursor.y_value - origin.y_value);
        //System.out.println("cursor: " + cursor.x_value + ", " + cursor.y_value);
        Point p = new Point();
        p.x_value = cursor.x_value;
        p.y_value = cursor.y_value;
        p.x_distance_from_origin = cursor.x_distance_from_origin;
        p.y_distance_from_origin = cursor.y_distance_from_origin;
        p.distance_score = 
            (float) (sqrt(p.x_distance_from_origin *p.x_distance_from_origin) 
            + (p.y_distance_from_origin * p.y_distance_from_origin));
        points_in_path.add(p);
    }
    
    @Override
    public void linetoRel(float x, float y) throws ParseException {
        cursor.x_value+=x;
        cursor.y_value+=y;
        cursor.x_distance_from_origin = abs(cursor.x_value - origin.x_value);
        cursor.y_distance_from_origin = abs(cursor.y_value - origin.y_value);
        //System.out.println("cursor: " + cursor.x_value + ", " + cursor.y_value);
        Point p = new Point();
        p.x_value = cursor.x_value;
        p.y_value = cursor.y_value;
        p.x_distance_from_origin = cursor.x_distance_from_origin;
        p.y_distance_from_origin = cursor.y_distance_from_origin;
        p.distance_score = 
            (float) (sqrt(p.x_distance_from_origin *p.x_distance_from_origin) 
            + (p.y_distance_from_origin * p.y_distance_from_origin));
        points_in_path.add(p);
    }

    @Override
    public void linetoVerticalRel(float y) throws ParseException {
        cursor.y_value+=y;
        cursor.x_distance_from_origin = abs(cursor.x_value - origin.x_value);
        cursor.y_distance_from_origin = abs(cursor.y_value - origin.y_value);
        //System.out.println("cursor: " + cursor.x_value + ", " + cursor.y_value);
        Point p = new Point();
        p.x_value = cursor.x_value;
        p.y_value = cursor.y_value;
        p.x_distance_from_origin = cursor.x_distance_from_origin;
        p.y_distance_from_origin = cursor.y_distance_from_origin;
        p.distance_score = 
            (float) (sqrt(p.x_distance_from_origin *p.x_distance_from_origin) 
            + (p.y_distance_from_origin * p.y_distance_from_origin));
        points_in_path.add(p);
    }    
    
    @Override
    public void linetoHorizontalRel(float x) throws ParseException {
        cursor.x_value+=x;
        cursor.x_distance_from_origin = abs(cursor.x_value - origin.x_value);
        cursor.y_distance_from_origin = abs(cursor.y_value - origin.y_value);
        //System.out.println("cursor: " + cursor.x_value + ", " + cursor.y_value);
        Point p = new Point();
        p.x_value = cursor.x_value;
        p.y_value = cursor.y_value;
        p.x_distance_from_origin = cursor.x_distance_from_origin;
        p.y_distance_from_origin = cursor.y_distance_from_origin;
        p.distance_score = 
            (float) (sqrt(p.x_distance_from_origin *p.x_distance_from_origin) 
            + (p.y_distance_from_origin * p.y_distance_from_origin));
        points_in_path.add(p);
    }    
    
}

class Point {
    float x_value = 0;
    float y_value = 0;
    float x_distance_from_origin=0;
    float y_distance_from_origin=0;
    float distance_score = 
            (float) (sqrt(x_distance_from_origin *x_distance_from_origin) 
            + (y_distance_from_origin * y_distance_from_origin));
}

