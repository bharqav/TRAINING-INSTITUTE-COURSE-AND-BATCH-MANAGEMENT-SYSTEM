import { Component } from '@angular/core'; import { Routes } from '@angular/router';
@Component({template:''}) class Page {}
export const routes: Routes = [{path:'',component:Page},{path:':section',component:Page}];
