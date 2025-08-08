package com.bayzdelivery.model;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "delivery")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Delivery implements Serializable{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "start_time")
    private Instant startTime;

    @NotNull
    @Column(name = "end_time")
    private Instant endTime;

    @Column(name = "distance")
    private Long distance;

    @Column(name = "price")
    private Long price;

    @Column(name = "commission")
    private Long commission;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "delivery_man_id", referencedColumnName = "id")
    Person deliveryMan;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", referencedColumnName = "id")
    Person customer;

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((distance == null) ? 0 : distance.hashCode());
        result = prime * result + ((deliveryMan == null) ? 0 : deliveryMan.hashCode());
        result = prime * result + ((endTime == null) ? 0 : endTime.hashCode());
        result = prime * result + ((id == null) ? 0 : id.hashCode());
        result = prime * result + ((customer == null) ? 0 : customer.hashCode());
        result = prime * result + ((startTime == null) ? 0 : startTime.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
      if (this == obj)
        return true;
      if (obj == null)
        return false;
      if (getClass() != obj.getClass())
        return false;
      Delivery other = (Delivery) obj;
      if (distance == null) {
        if (other.distance != null)
          return false;
      } else if (!distance.equals(other.distance))
        return false;
      if (deliveryMan == null) {
        if (other.deliveryMan != null)
          return false;
      } else if (!deliveryMan.equals(other.deliveryMan))
        return false;
      if (endTime == null) {
        if (other.endTime != null)
          return false;
      } else if (!endTime.equals(other.endTime))
        return false;
      if (id == null) {
        if (other.id != null)
          return false;
      } else if (!id.equals(other.id))
        return false;
      if (customer == null) {
        if (other.customer != null)
          return false;
      } else if (!customer.equals(other.customer))
        return false;
      if (startTime == null) {
        if (other.startTime != null)
          return false;
      } else if (!startTime.equals(other.startTime))
        return false;
      return true;
    }

    @Override
    public String toString() {
        return "Delivery [id=" + id + ", startTime=" + startTime + ", endTime=" + endTime + ", distance=" + distance + ", deliveryMan=" + deliveryMan + ", customer=" + customer + "]";
    }

}
