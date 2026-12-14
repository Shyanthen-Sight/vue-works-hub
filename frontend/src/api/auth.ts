import request from "@/utils/request";

import type{LoginUser} from "@/types";

export interface LoginParams {
  username: string;
  password: string;
}

//#######3.1认证模块#########
export function login(data: LoginParams): Promise<LoginUser> {
  return request.post('/login', data) as unknown as Promise<LoginUser>;
}

export function logout(): Promise<null> {
  return request.post('/logout') as unknown as Promise<null>;
}

export function getCurrentUser(): Promise<LoginUser> {
  return request.get('/auth/me') as unknown as Promise<LoginUser>
}
//##########################