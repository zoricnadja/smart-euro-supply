import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  standalone: false,
  selector: 'app-forbidden',
  templateUrl: './forbidden.component.html',
  styleUrl: './forbidden.component.scss'
})
export class ForbiddenComponent {
   
    constructor(private router: Router) {}
    
    goHome() {
        this.router.navigateByUrl('/');
    }

    goBack() {
        if (window.history.length > 1) {
            window.history.back();
        }
    }
}
