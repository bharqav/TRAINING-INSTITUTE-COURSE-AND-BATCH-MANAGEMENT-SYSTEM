import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Entity, Resource, ResourceMap } from './models';
@Injectable({providedIn:'root'})
export class ApiService {
 constructor(private http:HttpClient) {}
 private errors<T>(source:Observable<T>):Observable<T>{return source.pipe(catchError(error=>throwError(()=>error)));}
 list<R extends Resource>(resource:R):Observable<ResourceMap[R][]>{return this.errors(this.http.get<ResourceMap[R][]>('/api/'+resource));}
 get<R extends Resource>(resource:R,id:number):Observable<ResourceMap[R]>{return this.errors(this.http.get<ResourceMap[R]>('/api/'+resource+'/'+id));}
 create<R extends Resource>(resource:R,body:Entity):Observable<ResourceMap[R]>{return this.errors(this.http.post<ResourceMap[R]>('/api/'+resource,body));}
 update<R extends Resource>(resource:R,id:number,body:Entity):Observable<ResourceMap[R]>{return this.errors(this.http.put<ResourceMap[R]>('/api/'+resource+'/'+id,body));}
 delete(resource:Resource,id:number):Observable<void>{return this.errors(this.http.delete<void>('/api/'+resource+'/'+id));}
}
