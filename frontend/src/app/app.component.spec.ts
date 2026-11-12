import { TestBed } from '@angular/core/testing';
import { AppComponent } from './app.component';
import { provideHttpClient } from '@angular/common/http';
describe('AppComponent',()=>{beforeEach(async()=>{await TestBed.configureTestingModule({imports:[AppComponent],providers:[provideHttpClient()]}).compileComponents();});
 it('creates the admin dashboard',()=>{const fixture=TestBed.createComponent(AppComponent);fixture.detectChanges();expect(fixture.componentInstance).toBeTruthy();});
});
