package com.zeroy.huamei.hospital.api.common.aop.annotation;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.security.SecureRandom;

public class cardAuto {

    //ABCDEFGHJKLMNPQRSTUVWXYZ23456789
    //自动生成卡号+卡密

      //private static final String ALLOWED_CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private static final String ALLOWED_CHARACTERS = "23456789";



    public static void main(String[] args) throws IOException,InterruptedException{



        //long kh = 202409190497001L ;
        //202205102020000001L

        long kh = 2025092600063580001L ;
        int  km = 6358;
        String type ="";
        writeKahao(type,kh,km);


    }


    public static void writeKahao(String type,long kahao,int changdu) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter("D:\\卡号.txt"));
        for (int i=0;i<changdu;i++){
            String ka =  type + String.valueOf(kahao+i);
            String mima = generateRandomString();
            String zui = ka+"\t\t"+mima;
            bw.write(zui);
            bw.newLine();
            System.out.println(zui);

        }
        bw.close();
        System.out.println("写入成功");
    }

    public static String generateRandomString() {
        StringBuilder randomString = new StringBuilder(16);
        SecureRandom secureRandom = new SecureRandom();

        for (int i = 0; i < 6; i++) {
            int randomIndex = secureRandom.nextInt(ALLOWED_CHARACTERS.length());
            char randomChar = ALLOWED_CHARACTERS.charAt(randomIndex);
            randomString.append(randomChar);
        }

        return randomString.toString();
    }
}
