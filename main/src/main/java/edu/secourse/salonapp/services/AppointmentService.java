package edu.secourse.salonapp.services;

import edu.secourse.salonapp.models.Customer;
import edu.secourse.salonapp.models.Stylist;

import java.util.Date;

public class AppointmentService {
    private Date dateTime ;
    private Customer customer;
    private Stylist stylist;
    private AppointmentService service;
    private String status;
    private Double amountPaid;
    private String paymentMethod ;

    private Double price;

    public AppointmentService() {
    }

    public AppointmentService(Date dateTime, Customer customer, Stylist stylist, AppointmentService service, String status, Double amountPaid, String paymentMethod, Double price) {
        this.dateTime = dateTime;
        this.customer = customer;
        this.stylist = stylist;
        this.service = service;
        this.status = status;
        this.amountPaid = amountPaid;
        this.paymentMethod = paymentMethod;
        this.price = price;
    }

    public Double getPrice() {

        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }


    public Date getDateTime() {
        return dateTime;
    }

    public void setDateTime(Date dateTime) {
        this.dateTime = dateTime;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Stylist getStylist() {
        return stylist;
    }

    public void setStylist(Stylist stylist) {
        this.stylist = stylist;
    }

    public AppointmentService getService() {
        return service;
    }

    public void setService(AppointmentService service) {
        this.service = service;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Double getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(Double amountPaid) {
        this.amountPaid = amountPaid;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void cancel(AppointmentService service){
        this.service  = null;
    }

}
