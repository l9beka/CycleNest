/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package orchestrator;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 *
 * @author young
 */
public class Request {

  

    @JsonProperty("id")
    private String requestId;

    @JsonProperty("item_id")
    private String itemId;

    
    @JsonProperty("status")
    private String status; 

    public Request() {
    }
    public Request(String itemId) {
        
        this.requestId = itemId;       
        this.itemId = itemId;
        this.status = "pending";
    }

   

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
       
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
