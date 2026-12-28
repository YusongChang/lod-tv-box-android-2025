package com.android.lod;
import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.util.Arrays;

public class SocketThread extends Thread{
    private static final String LOG_TAG = "SocketServerThread";
    private FgService m_fgService;
    private String [] messageLine;
    public SocketThread(FgService bgService){
        m_fgService = bgService;
    }

    @Override
    public void run(){
        while(true){
            try
            {
                // Wait for new client connection
                Log.i(LOG_TAG, "Waiting for client connection…");
                Socket socketClient = m_fgService.serverSocket.accept();

                Log.i(LOG_TAG, "Accepted connection from " + socketClient.getInetAddress().getHostAddress());

                // Read input from client socket
                InputStream is = socketClient.getInputStream();
                OutputStream os = socketClient.getOutputStream();
                BufferedReader br = new BufferedReader(new InputStreamReader(is));
                String sLine = null;

                while (!socketClient.isClosed())
                {
                    os.write("SUCCESS".getBytes("UTF-8"));

                    // Read a line
                    sLine = br.readLine(); // 這會阻塞直到client 結束連接
                    if (sLine == null)
                    {
                        break;
                    }else{
                        messageLine = sLine.split("\\|");
                    }
                }

                if(messageLine != null && messageLine.length > 0){
                    m_fgService.messageLine = messageLine;
                    m_fgService.messageHandler.sendEmptyMessage(1);
                }

                // Close streams
                br.close();
                os.close();
                is.close();
                messageLine = new String[0];
                // Close client socket
                Log.i(LOG_TAG, "Read data from client ok. Close connection from " + socketClient.getInetAddress().getHostAddress());
                socketClient.close();
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }

            // Stop loop when server socket is closed
            if (m_fgService.serverSocket.isClosed())
            {
                break;
            }
        }
    }

}
