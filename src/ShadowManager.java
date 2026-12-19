public class ShadowManager {
    void renderShadowMap(Scene s){
        for(Light l : s.lights.values()){
            Matrix lightMatrix = l.combinedMatrix;
            double[] lData = lightMatrix.data;
            for(Entity e : s.entities.values()){
                if(e.indices == null || !e.affectedByShadowMap) continue;
                int indicesSize = e.indices.length;
                int index = e.globalVerticeOffset*s.STRIDE;
                for(int i = 0; i < indicesSize; i+=3){
                    int p0 = e.indices[i]*s.STRIDE;
                    int p1 = e.indices[i+1]*s.STRIDE;
                    int p2 = e.indices[i+2]*s.STRIDE;
                    
                    double x0 = s.globalVertices[index+p0+Scene.WX_OFFSET];
                    double y0 = s.globalVertices[index+p0+Scene.WY_OFFSET];
                    double z0 = s.globalVertices[index+p0+Scene.WZ_OFFSET];
                    double w0 = s.globalVertices[index+p0+Scene.WW_OFFSET];

                    double x1 = s.globalVertices[index+p1+Scene.WX_OFFSET];
                    double y1 = s.globalVertices[index+p1+Scene.WY_OFFSET];
                    double z1 = s.globalVertices[index+p1+Scene.WZ_OFFSET];
                    double w1 = s.globalVertices[index+p1+Scene.WW_OFFSET];

                    double x2 = s.globalVertices[index+p2+Scene.WX_OFFSET];
                    double y2 = s.globalVertices[index+p2+Scene.WY_OFFSET];
                    double z2 = s.globalVertices[index+p2+Scene.WZ_OFFSET];
                    double w2 = s.globalVertices[index+p2+Scene.WW_OFFSET];

                    double lx0 = lData[0]*x0 + lData[1]*y0 + lData[2]*z0 + lData[3]*w0;
                    double ly0 = lData[4]*x0 + lData[5]*y0 + lData[6]*z0 + lData[7]*w0;
                    double lz0 = lData[8]*x0 + lData[9]*y0 + lData[10]*z0 + lData[11]*w0;
                    double lw0 = lData[12]*x0 + lData[13]*y0 + lData[14]*z0 + lData[15]*w0;

                    double lx1 = lData[0]*x1 + lData[1]*y1 + lData[2]*z1 + lData[3]*w1;
                    double ly1 = lData[4]*x1 + lData[5]*y1 + lData[6]*z1 + lData[7]*w1;
                    double lz1 = lData[8]*x1 + lData[9]*y1 + lData[10]*z1 + lData[11]*w1;
                    double lw1 = lData[12]*x1 + lData[13]*y1 + lData[14]*z1 + lData[15]*w1;
                    
                    double lx2 = lData[0]*x2 + lData[1]*y2 + lData[2]*z2 + lData[3]*w2;
                    double ly2 = lData[4]*x2 + lData[5]*y2 + lData[6]*z2 + lData[7]*w2;
                    double lz2 = lData[8]*x2 + lData[9]*y2 + lData[10]*z2 + lData[11]*w2;
                    double lw2 = lData[12]*x2 + lData[13]*y2 + lData[14]*z2 + lData[15]*w2;

                    if(lw0 <= 0 || lw1 <= 0 || lw2 <= 0){
                        continue;
                    }
                    double w0Inv = 1.0/lw0;
                    double w1Inv = 1.0/lw1;
                    double w2Inv = 1.0/lw2;

                    lx0 *= w0Inv; ly0 *= w0Inv; lz0 *= w0Inv;
                    lx1 *= w1Inv; ly1 *= w1Inv; lz1 *= w1Inv;
                    lx2 *= w2Inv; ly2 *= w2Inv; lz2 *= w2Inv;

                    double widthMult = 0.5*l.shadowMapWidth;
                    double lengthMult = 0.5*l.shadowMapLength;

                    lx0 = (1+lx0)*widthMult;
                    ly0 = (1-ly0)*lengthMult;

                    lx1 = (1+lx1)*widthMult;
                    ly1 = (1-ly1)*lengthMult;
                    
                    lx2 = (1+lx2)*widthMult;
                    ly2 = (1-ly2)*lengthMult;

                    double denominator = (ly1 - ly2) * (lx0 - lx2) + (lx2 - lx1) * (ly0 - ly2);
                    if(Math.abs(denominator) < 1e-6) continue;
                    double invDenom = 1.0 / denominator;
                    int xMin = Math.max(0, (int) Math.floor(Math.min(lx0, Math.min(lx1, lx2))));
                    int xMax = Math.min(l.shadowMapWidth-1, (int) Math.ceil(Math.max(lx0, Math.max(lx1, lx2))));
                    int yMin = Math.max(0, (int) Math.floor(Math.min(ly0, Math.min(ly1, ly2))));
                    int yMax = Math.min(l.shadowMapLength-1, (int) Math.ceil(Math.max(ly0, Math.max(ly1, ly2))));
                    for(int py = yMin; py <= yMax; py++){
                        int yOffset = py * l.shadowMapWidth;
                        for(int px = xMin; px <= xMax; px++){
                            double b0 = ((ly1 - ly2) * (px - lx2) + (lx2 - lx1) * (py - ly2)) * invDenom;
                            double b1 = ((ly2 - ly0) * (px - lx2) + (lx0 - lx2) * (py - ly2)) * invDenom;
                            double b2 = 1.0 - b0 - b1;
                            if(b0 >= 0 && b1 >= 0 && b2 >= 0){
                                double depth = b0*lz0 + b1*lz1 + b2*lz2;
                                int idx = yOffset + px;
                                if(depth > l.shadowMap[idx]){
                                    l.shadowMap[idx] = depth;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    void initializeSceneShadowBuffers(Scene s){
        for(Light l : s.lights.values()){
            l.initializeShadowMappingValues(1080, 1080);
        }
    }
    void clearShadowBuffers(Scene s){
        for(Light l : s.lights.values()){
            l.fillShadowBuffer();
        }
    }
}
