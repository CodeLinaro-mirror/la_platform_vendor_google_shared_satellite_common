package com.google.android.satellite.aidl;

 /**
  * Copies consumer pattern for an operation that requires void result from another process to
  * finish.
  */
 oneway interface IVoidConsumer {
    void accept();
 }