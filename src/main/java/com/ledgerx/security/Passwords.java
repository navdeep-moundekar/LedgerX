package com.ledgerx.security;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Passwords {
    private static final int ITERATIONS=600_000;
    private static final SecureRandom RANDOM=new SecureRandom();
    private Passwords(){}
    public static String hash(char[] password){
        byte[] salt=new byte[16]; RANDOM.nextBytes(salt);
        return ITERATIONS+":"+Base64.getEncoder().encodeToString(salt)+":"+Base64.getEncoder().encodeToString(derive(password,salt,ITERATIONS));
    }
    public static boolean matches(char[] password,String stored){
        try {
            String[] p=stored.split(":"); if(p.length!=3)return false;
            int n=Integer.parseInt(p[0]); if(n<100_000||n>2_000_000)return false;
            return MessageDigest.isEqual(Base64.getDecoder().decode(p[2]),derive(password,Base64.getDecoder().decode(p[1]),n));
        } catch(IllegalArgumentException e){return false;}
    }
    private static byte[] derive(char[] password,byte[] salt,int iterations){
        PBEKeySpec spec=new PBEKeySpec(password,salt,iterations,256);
        try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();}
        catch(GeneralSecurityException e){throw new IllegalStateException("Password hashing unavailable",e);}
        finally{spec.clearPassword();}
    }
}
