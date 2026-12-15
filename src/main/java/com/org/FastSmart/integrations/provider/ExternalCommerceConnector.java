package com.org.FastSmart.integrations.provider;import com.org.FastSmart.integrations.entity.ExternalStoreConnection;
public interface ExternalCommerceConnector{boolean supports(String platform);SyncResult synchronize(ExternalStoreConnection connection,String jobType)throws Exception;record SyncResult(int created,int updated,int unchanged){}}
