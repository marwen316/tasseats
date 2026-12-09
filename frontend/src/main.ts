import {Component, signal, computed} from '@angular/core';
import {bootstrapApplication} from '@angular/platform-browser';
import {HttpClient, provideHttpClient} from '@angular/common/http';
interface Product {id:number;nameFr:string;nameEn:string;priceCents:number}
@Component({selector:'app-root',template:`
<header><strong>TASSEATS</strong><nav><button (click)="en.set(!en())">{{en()?'FR':'EN'}}</button><span>{{en()?'Cart':'Panier'}} ({{cart().length}})</span></nav></header>
<main><section class="hero"><small>TASSEATS</small><h1>{{en()?'Authentic flavours':'Des saveurs authentiques'}}</h1><p>{{en()?'Discover our food collection.':'Découvrez notre sélection gourmande.'}}</p></section>
<h2>{{en()?'Our products':'Nos produits'}}</h2>
@if(error()){<p role="alert">{{en()?'Catalog unavailable':'Catalogue indisponible'}}</p>}
@else if(loading()){<p>{{en()?'Loading…':'Chargement…'}}</p>}
@else if(!products().length){<p>{{en()?'Coming soon':'Bientôt disponibles'}}</p>}
<section class="products">@for(p of products();track p.id){<article><h3>{{en()?p.nameEn:p.nameFr}}</h3><p>{{money(p.priceCents)}}</p><button (click)="add(p)">{{en()?'Add to cart':'Ajouter au panier'}}</button></article>}</section>
<h2>{{en()?'Cart':'Panier'}}</h2>@for(p of cart();track $index;let i=$index){<p>{{en()?p.nameEn:p.nameFr}} — {{money(p.priceCents)}} <button (click)="remove(i)">{{en()?'Remove':'Retirer'}}</button></p>}
<strong>Total : {{money(total())}}</strong><p>{{en()?'Checkout not available yet.':'Paiement pas encore disponible.'}}</p></main>`})
class App {
 en=signal(false); products=signal<Product[]>([]);cart=signal<Product[]>([]);error=signal(false);loading=signal(true);
 total=computed(()=>this.cart().reduce((s,p)=>s+p.priceCents,0));
 constructor(http:HttpClient){http.get<Product[]>('/api/products').subscribe({next:p=>{this.products.set(p);this.loading.set(false)},error:()=>{this.error.set(true);this.loading.set(false)}})}
 add(p:Product){this.cart.update(c=>[...c,p])}
 remove(i:number){this.cart.update(c=>c.filter((_,j)=>i!==j))}
 money(c:number){return new Intl.NumberFormat(this.en()?'en-GB':'fr-FR',{style:'currency',currency:'EUR'}).format(c/100)}
}
bootstrapApplication(App,{providers:[provideHttpClient()]});
