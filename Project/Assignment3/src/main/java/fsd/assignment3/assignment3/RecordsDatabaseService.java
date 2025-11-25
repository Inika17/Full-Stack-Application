package fsd.assignment3.assignment3;/*
 * RecordsDatabaseService.java
 *
 * The service threads for the records database server.
 * This class implements the database access service, i.e. opens a JDBC connection
 * to the database, makes and retrieves the query, and sends back the result.
 *
 * author: <2611656>
 *
 */

import java.io.*;
//import java.io.OutputStreamWriter;

import java.net.Socket;

import java.util.StringTokenizer;

import java.sql.*;
import javax.sql.rowset.*;
    //Direct import of the classes CachedRowSet and CachedRowSetImpl will fail becuase
    //these clasess are not exported by the module. Instead, one needs to impor
    //javax.sql.rowset.* as above.



public class RecordsDatabaseService extends Thread{

    private Socket serviceSocket = null;
    private String[] requestStr  = new String[2]; //One slot for artist's name and one for recordshop's name.
    private ResultSet outcome   = null;

	//JDBC connection
    private String USERNAME = Credentials.USERNAME;
    private String PASSWORD = Credentials.PASSWORD;
    private String URL      = Credentials.URL;



    //Class constructor
    public RecordsDatabaseService(Socket aSocket){
		//TO BE COMPLETED
        serviceSocket = aSocket;
        this.start();
    }


    //Retrieve the request from the socket
    public String[] retrieveRequest()
    {
        this.requestStr[0] = ""; //For artist
        this.requestStr[1] = ""; //For recordshop
		
		String tmp = "";
        try {
			//TO BE COMPLETED
            //Remove termination character ('#') from incoming message (string)
            //Remaining message is 2 parameters of query
            // (surname and city of record shop separated by semicolon
            // eg 'Sheeran;Cardiff')
            //Method must parse message splitting into two components
            //Return String[] with two elements: (1) artist surname, (2) record shop
			InputStream socketStream = this.serviceSocket.getInputStream();
            InputStreamReader socketReader = new InputStreamReader(socketStream);
            StringBuffer stringBuffer = new StringBuffer();
            char x;
            while (true)
            {
                //System.out.println("Service thread: reading characters ");
                x = (char) socketReader.read();
                //System.out.println("Service thread " + x);
                if (x == '#')
                    break;
                stringBuffer.append(x);
            }
            this.requestStr = stringBuffer.toString().split(";");
            if (this.requestStr.length == 0 || this.requestStr.length == 1){
                this.requestStr = new String[2];
                this.requestStr[0] = "";
                this.requestStr[1] = "";
            }
         }catch(IOException e){
            System.out.println("Service thread " + this.getId() + ": " + e);
        }
        return this.requestStr;
    }


    //Parse the request command and execute the query
    //TO BE COMPLETED -  Watch out! You may need to reset the iterator of the row set.
    //Transfer contents of ResultSet obtained from executing query into a CachedRowSet object
    // that can survive closing the connection and can be sent over a socket (can be serializable)
    //Returns a flag indicating whether service has been attended successfully (boolean)
    public boolean attendRequest()
    {
        boolean flagRequestAttended = true;
		this.outcome = null;
        String sql = "SELECT record.title, record.label, record.genre, record.RRP, COUNT(*) FROM recordcopy INNER JOIN record ON recordcopy.recordid = record.recordid INNER JOIN recordshop ON recordshop.recordshopid = recordcopy.recordshopid INNER JOIN artist ON record.artistid = artist.artistid WHERE artist.lastname = ? AND recordshop.city = ? GROUP BY record.title, record.label, record.genre, record.RRP;";
        //TO BE COMPLETED - Update this line as needed.

        try {
			//Connet to the database
			//TO BE COMPLETED
            Class.forName("org.postgresql.Driver");
            //DriverManager.registerDriver(new org.postgresql.Driver());
            Connection con = DriverManager.getConnection(URL,USERNAME,PASSWORD);

			//Make the query
			//TO BE COMPLETED
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1,requestStr[0]);
            pstmt.setString(2,requestStr[1]);
			
			//Process query
			//TO BE COMPLETED
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()){
                flagRequestAttended = false;
            }

            //TO TRANSFER CONTENTS OF ResultSet into CachedRowSet object, use:
            RowSetFactory aFactory = RowSetProvider.newFactory();
            CachedRowSet crs = aFactory.createCachedRowSet();
            crs.populate(rs); //with rs being the ResultSet variable

            this.outcome = crs;

            //rs.beforeFirst();
            while (crs.next()) {
                System.out.println(crs.getString(1) + " | " +
                        crs.getString(2) + " | " +
                        crs.getString(3) + " | " +
                        crs.getString(4) + " | " +
                        crs.getString(5));
            }
            crs.beforeFirst();
            //Clean up
			//TO BE COMPLETED
            con.close();
			
		} catch (Exception e)
		    {
                System.out.println(e);
                flagRequestAttended = false;
            }

        return flagRequestAttended;
    }



    //Wrap and return service outcome
    public void returnServiceOutcome(){
        try {
			//Return outcome
			//TO BE COMPLETED
            OutputStream outcomeStream = this.serviceSocket.getOutputStream();
            ObjectOutputStream outcomeStreamWriter = new ObjectOutputStream(outcomeStream);
            outcomeStreamWriter.writeObject(this.outcome);
            outcomeStreamWriter.flush();
			
            System.out.println("Service thread " + this.getId() + ": Service outcome returned; " + this.outcome);
            
			//Terminating connection of the service socket
			//TO BE COMPLETED
			this.serviceSocket.close();
			
        }catch (IOException e){
            System.out.println("Service thread " + this.getId() + ": " + e);
        }
    }


    //The service thread run() method
    public void run()
    {
		try {
			System.out.println("\n============================================\n");
            //Retrieve the service request from the socket
            this.retrieveRequest();
            System.out.println("Service thread " + this.getId() + ": Request retrieved: "
						+ "artist->" + this.requestStr[0] + "; recordshop->" + this.requestStr[1]);

            //Attend the request
            boolean tmp = this.attendRequest();

            //Send back the outcome of the request
            if (!tmp)
                System.out.println("Service thread " + this.getId() + ": Unable to provide service.");
            this.returnServiceOutcome();

        }catch (Exception e){
            System.out.println("Service thread " + this.getId() + ": " + e);
        }
        //Terminate service thread (by exiting run() method)
        System.out.println("Service thread " + this.getId() + ": Finished service.");
    }

}
