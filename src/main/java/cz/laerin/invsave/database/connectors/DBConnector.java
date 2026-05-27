package cz.laerin.invsave.database.connectors;

import java.sql.Connection;

public interface DBConnector {
   void connect();

   void disconnect();

   boolean isConnected();

   Connection getConnection();

   void unLockConnection();
}
