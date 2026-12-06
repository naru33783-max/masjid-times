import math, datetime
d2r=math.pi/180
def sind(x):return math.sin(x*d2r)
def cosd(x):return math.cos(x*d2r)
def fix(a,m):
    a=a-m*math.floor(a/m);return a
def jd(y,m,d):
    if m<=2:y-=1;m+=12
    A=math.floor(y/100);B=2-A+math.floor(A/4)
    return math.floor(365.25*(y+4716))+math.floor(30.6001*(m+1))+d+B-1524.5
def sun(j):
    D=j-2451545.0
    g=fix(357.529+0.98560028*D,360);q=fix(280.459+0.98564736*D,360)
    L=fix(q+1.915*sind(g)+0.020*sind(2*g),360)
    e=23.439-0.00000036*D
    RA=math.atan2(cosd(e)*sind(L),cosd(L))/d2r/15;RA=fix(RA,24)
    return math.asin(sind(e)*sind(L))/d2r, q/15-RA
def times(y,m,d,lat,lng,tz,fa,ia,asr=1):
    j=jd(y,m,d)-lng/(15*24)
    def at(ang,t,ccw=False):
        dec,eq=sun(j+t/24)
        noon=12-eq
        x=(-sind(ang)-sind(lat)*sind(dec))/(cosd(lat)*cosd(dec))
        h=math.acos(x)/d2r/15
        return noon-h if not ccw else noon+h
    off=tz-lng/15
    def noon():
        dec,eq=sun(j+.5);return 12-eq
    dec,eq=sun(j+.5)
    ang=-math.atan(1/(asr+math.tan(abs(lat-dec)*d2r)))/d2r
    ang=-(math.atan2(1,asr+math.tan(abs(lat-dec)*d2r))/d2r)
    r={'fajr':at(fa,5)+off,'sunrise':at(0.833,6)+off,'dhuhr':noon()+off,
       'asr':at(ang,15,True)+off,'maghrib':at(0.833,18,True)+off,'isha':at(ia,19,True)+off}
    return r
def f(h):
    h=fix(h+0.5/60,24);return "%02d:%02d"%(int(h),int((h-int(h))*60))
if __name__=="__main__":
    ref=dict(fajr="05:04",sunrise="06:23",dhuhr="11:52",asr="14:59",maghrib="17:20",isha="18:50")
    for fa,ia in[(18,18),(18.5,18),(19.5,17.5),(18,17.5),(19,18),(18,19.5)]:
        r=times(2026,11,18,23.588,58.383,4,fa,ia)
        print(fa,ia,{k:f(v) for k,v in r.items()})
    print(ref)
