import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../services/order.service';
import { Order } from '../../models/order.model';
import { Router } from '@angular/router';

@Component({
  selector: 'app-my-orders',
  standalone: false,
  templateUrl: './my-orders.component.html',
  styleUrls: ['./my-orders.component.scss']
})
export class MyOrdersComponent implements OnInit {

    orders: Order[] = [];

    constructor(private orderService: OrderService, private router: Router) {}

    ngOnInit(): void {
        this.orderService.getMyOrders().subscribe((o) => {
        this.orders = o;
        console.log(this.orders);
        });
    }

    createNewOrder() {
        this.router.navigate(['/orders/new']);
    }
}
