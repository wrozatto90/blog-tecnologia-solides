export class AuthService {
  api = "http://localhost:8080/api/auth";
  tokenKey = "blog_token";
  async register(username:string, email:string, password:string){
    const res = await fetch(this.api + "/register", {
      method: "POST",
      headers: {"Content-Type":"application/json"},
      body: JSON.stringify({username,email,password})
    });
    return res.json();
  }
  async login(username:string, password:string){
    const res = await fetch(this.api + "/login", {
      method: "POST",
      headers: {"Content-Type":"application/json"},
      body: JSON.stringify({username,password})
    });
    return res.json();
  }
  setToken(token:string){ localStorage.setItem(this.tokenKey, token); }
  getToken(){ return localStorage.getItem(this.tokenKey); }
}
