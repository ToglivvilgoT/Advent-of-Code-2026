y=list(open('input/day04/real.txt'))
y=[''.join(d.strip()for d in y)]+y
a,*b=(next(filter(lambda i:all(len({l[c]for c in range(n,len(l)-1,i)}-{'?'})<2for n in range(i)),range(1,len(l))))for l in y)
print(a,sum(b))