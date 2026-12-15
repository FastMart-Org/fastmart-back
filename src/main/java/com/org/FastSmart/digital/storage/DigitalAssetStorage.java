package com.org.FastSmart.digital.storage;
import java.io.InputStream;import java.util.UUID;
public interface DigitalAssetStorage{String store(UUID assetId,String originalName,InputStream content)throws Exception;InputStream open(String storageKey)throws Exception;String createAccessToken(UUID assetId,UUID userId,long expiresAtEpoch);boolean verifyAccessToken(UUID assetId,UUID userId,long expiresAtEpoch,String signature);}
